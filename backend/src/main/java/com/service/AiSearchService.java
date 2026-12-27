package com.service;

import com.config.AiProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

@Service
public class AiSearchService {
    private final AiProperties properties;
    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedJdbc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;
    private final Map<String, ConcurrentLinkedDeque<Long>> requestWindows = new ConcurrentHashMap<>();

    public AiSearchService(AiProperties properties,
                           JdbcTemplate jdbcTemplate,
                           NamedParameterJdbcTemplate namedJdbc,
                           RestTemplateBuilder restTemplateBuilder) {
        this.properties = properties;
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbc = namedJdbc;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofMillis(Math.max(1000, properties.getTimeoutMs() / 2)))
                .setReadTimeout(Duration.ofMillis(Math.max(1000, properties.getTimeoutMs())))
                .build();
    }

    public Map<String, Object> search(String query, int limit, String clientIp) {
        long started = System.currentTimeMillis();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("aiUsed", false);
        result.put("fallback", false);
        result.put("intent", Collections.emptyMap());
        result.put("summary", "");
        result.put("list", Collections.emptyList());
        String error = null;
        try {
            if (StringUtils.isBlank(query) || query.length() > 200) {
                throw new IllegalArgumentException("查询内容应为1至200字");
            }
            if (StringUtils.isBlank(properties.getApiKey())) {
                error = "AI_API_KEY未配置";
                return fallback(query, limit, result, error, started, clientIp, false);
            }
            if (!allowRequest(clientIp)) {
                error = "AI查询过于频繁";
                return fallback(query, limit, result, error, started, clientIp, false);
            }
            int safeResultLimit = Math.max(1, Math.min(limit > 0 ? limit : properties.getMaxResults(), properties.getMaxResults()));
            Map<String, Object> intent = parseIntent(query);
            result.put("intent", intent);
            List<Map<String, Object>> candidates = findCandidates(intent, properties.getMaxCandidates());
            if (candidates.isEmpty()) {
                result.put("aiUsed", true);
                result.put("summary", "没有找到符合硬条件的可租房源，可以尝试放宽预算、位置或租期。");
                logSearch(query, true, false, true, System.currentTimeMillis() - started, 0, null, clientIp);
                return result;
            }
            Map<String, Object> ranked = rankCandidates(query, intent, candidates, safeResultLimit);
            result.put("aiUsed", true);
            result.put("fallback", false);
            result.put("summary", ranked.get("summary"));
            result.put("list", ranked.get("list"));
            logSearch(query, true, false, true, System.currentTimeMillis() - started,
                    ((List<?>) ranked.get("list")).size(), null, clientIp);
            return result;
        } catch (Exception e) {
            error = e.getMessage();
            return fallback(query, limit, result, error, started, clientIp, true);
        }
    }

    private Map<String, Object> parseIntent(String query) throws Exception {
        String system = "你是租房检索条件解析器。只返回JSON，不要解释。字段为："
                + "minRent,maxRent,maxMinLeaseMonths,campusDistanceMaxM,availableBefore,"
                + "locationKeywords,layouts,rentTypes,facilities,keywords。"
                + "未知字段用null或空数组。金额单位为元，租期单位为月，距离单位为米，日期为yyyy-MM-dd。";
        String user = "用户找房需求：" + query + "。请输出严格JSON。";
        Map<String, Object> json = callModel(system, user);
        return normalizeIntent(json);
    }

    private Map<String, Object> rankCandidates(String query, Map<String, Object> intent,
                                               List<Map<String, Object>> candidates, int limit) throws Exception {
        String system = "你是校园租房推荐助手。只能从候选房源中选择，不能虚构ID。"
                + "只返回JSON：{\"summary\":\"不超过80字\",\"matches\":[{\"id\":123,\"reason\":\"不超过60字\"}]}。"
                + "结果按推荐程度排序，最多返回指定数量。";
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("query", query);
        payload.put("intent", intent);
        payload.put("limit", limit);
        payload.put("candidates", candidates);
        String user = "请完成候选房源排序和推荐理由。输入：" + objectMapper.writeValueAsString(payload);
        Map<String, Object> json = callModel(system, user);
        List<Map<String, Object>> matches = asMapList(json.get("matches"));
        Map<Long, Map<String, Object>> candidateMap = new HashMap<>();
        for (Map<String, Object> candidate : candidates) {
            candidateMap.put(asLong(candidate.get("id")), candidate);
        }
        List<Map<String, Object>> list = new ArrayList<>();
        Set<Long> used = new LinkedHashSet<>();
        for (Map<String, Object> match : matches) {
            Long id = optionalLong(match.get("id"));
            if (id == null || used.contains(id) || !candidateMap.containsKey(id)) continue;
            Map<String, Object> item = new LinkedHashMap<>(candidateMap.get(id));
            String reason = stringValue(match.get("reason"));
            if (StringUtils.isBlank(reason)) reason = "与查询条件较为匹配";
            item.put("aiReason", reason.length() > 60 ? reason.substring(0, 60) : reason);
            list.add(item);
            used.add(id);
            if (list.size() >= limit) break;
        }
        if (list.isEmpty()) throw new IllegalStateException("模型未返回有效候选房源");
        Map<String, Object> result = new LinkedHashMap<>();
        String summary = stringValue(json.get("summary"));
        result.put("summary", StringUtils.isBlank(summary) ? "已根据你的需求完成房源筛选。" : summary);
        result.put("list", list);
        return result;
    }

    private Map<String, Object> callModel(String system, String user) throws Exception {
        String base = properties.getBaseUrl() == null ? "" : properties.getBaseUrl().replaceAll("/+$", "");
        if (StringUtils.isBlank(base) || StringUtils.isBlank(properties.getModel())) {
            throw new IllegalStateException("AI接口配置不完整");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(properties.getApiKey());
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(message("system", system));
        messages.add(message("user", user));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", properties.getModel());
        body.put("temperature", 0.1);
        body.put("messages", messages);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        Map<?, ?> response = restTemplate.exchange(base + "/chat/completions", HttpMethod.POST, entity, Map.class).getBody();
        if (response == null) throw new IllegalStateException("AI接口返回为空");
        List<?> choices = asList(response.get("choices"));
        if (choices.isEmpty()) throw new IllegalStateException("AI接口未返回候选结果");
        Map<?, ?> first = (Map<?, ?>) choices.get(0);
        Map<?, ?> message = (Map<?, ?>) first.get("message");
        String content = message == null ? null : stringValue(message.get("content"));
        if (StringUtils.isBlank(content)) throw new IllegalStateException("AI接口未返回文本内容");
        int start = content.indexOf('{');
        int end = content.lastIndexOf('}');
        if (start < 0 || end < start) throw new IllegalStateException("AI返回不是JSON");
        return objectMapper.readValue(content.substring(start, end + 1), new TypeReference<Map<String, Object>>() {});
    }

    private Map<String, String> message(String role, String content) {
        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private Map<String, Object> normalizeIntent(Map<String, Object> raw) {
        Map<String, Object> intent = new LinkedHashMap<>();
        intent.put("minRent", boundedInt(raw.get("minRent"), 0, 100000));
        intent.put("maxRent", boundedInt(raw.get("maxRent"), 0, 100000));
        if (intent.get("minRent") != null && intent.get("maxRent") != null
                && ((Integer) intent.get("minRent")) > ((Integer) intent.get("maxRent"))) {
            intent.put("minRent", null);
        }
        intent.put("maxMinLeaseMonths", boundedInt(raw.get("maxMinLeaseMonths"), 1, 60));
        intent.put("campusDistanceMaxM", boundedInt(raw.get("campusDistanceMaxM"), 1, 50000));
        intent.put("availableBefore", dateString(raw.get("availableBefore")));
        intent.put("locationKeywords", stringList(raw.get("locationKeywords"), 6, 30));
        intent.put("layouts", stringList(raw.get("layouts"), 6, 30));
        intent.put("rentTypes", stringList(raw.get("rentTypes"), 6, 20));
        intent.put("facilities", stringList(raw.get("facilities"), 8, 20));
        intent.put("keywords", stringList(raw.get("keywords"), 10, 30));
        return intent;
    }

    private List<Map<String, Object>> findCandidates(Map<String, Object> intent, int limit) {
        StringBuilder sql = new StringBuilder("SELECT id,fangyuanbianhao,fangyuanmingcheng,huxing,area_value,pingfangshu,weizhi,jianjie,"
                + "chuzuleixing,zujin,zhuangxiuqingkuang,min_lease_months,campus_distance_m,available_date,facilities,"
                + "qitaxinxi,average_score,review_count FROM fangyuanxinxi WHERE sfsh='是' AND rent_status='可租'");
        MapSqlParameterSource params = new MapSqlParameterSource();
        Integer minRent = (Integer) intent.get("minRent");
        Integer maxRent = (Integer) intent.get("maxRent");
        Integer maxMinLeaseMonths = (Integer) intent.get("maxMinLeaseMonths");
        Integer maxDistance = (Integer) intent.get("campusDistanceMaxM");
        String availableBefore = stringValue(intent.get("availableBefore"));
        if (minRent != null) { sql.append(" AND zujin>=:minRent"); params.addValue("minRent", minRent); }
        if (maxRent != null) { sql.append(" AND zujin<=:maxRent"); params.addValue("maxRent", maxRent); }
        if (maxMinLeaseMonths != null) { sql.append(" AND min_lease_months<=:maxMinLeaseMonths"); params.addValue("maxMinLeaseMonths", maxMinLeaseMonths); }
        if (maxDistance != null) { sql.append(" AND campus_distance_m IS NOT NULL AND campus_distance_m<=:maxDistance"); params.addValue("maxDistance", maxDistance); }
        if (StringUtils.isNotBlank(availableBefore)) { sql.append(" AND (available_date IS NULL OR available_date<=:availableBefore)"); params.addValue("availableBefore", availableBefore); }
        appendIn(sql, params, "huxing", "layouts", (List<String>) intent.get("layouts"));
        appendIn(sql, params, "chuzuleixing", "rentTypes", (List<String>) intent.get("rentTypes"));
        appendLikes(sql, params, Arrays.asList("weizhi", "fangyuanmingcheng", "jianjie", "qitaxinxi"),
                "locations", (List<String>) intent.get("locationKeywords"));
        appendLikes(sql, params, Arrays.asList("fangyuanmingcheng", "weizhi", "jianjie", "qitaxinxi", "facilities"),
                "keywords", (List<String>) intent.get("keywords"));
        appendFacilities(sql, params, (List<String>) intent.get("facilities"));
        params.addValue("limit", Math.max(1, Math.min(limit, 50)));
        sql.append(" ORDER BY average_score DESC,addtime DESC LIMIT :limit");
        return namedJdbc.queryForList(sql.toString(), params);
    }

    private void appendIn(StringBuilder sql, MapSqlParameterSource params, String column,
                          String prefix, List<String> values) {
        if (values == null || values.isEmpty()) return;
        sql.append(" AND ").append(column).append(" IN (");
        for (int i = 0; i < values.size(); i++) {
            String key = prefix + i;
            if (i > 0) sql.append(',');
            sql.append(':').append(key);
            params.addValue(key, values.get(i));
        }
        sql.append(')');
    }

    private void appendLikes(StringBuilder sql, MapSqlParameterSource params, List<String> columns,
                             String prefix, List<String> values) {
        if (values == null || values.isEmpty()) return;
        sql.append(" AND (");
        boolean first = true;
        int index = 0;
        for (String value : values) {
            for (String column : columns) {
                if (!first) sql.append(" OR ");
                String key = prefix + index++;
                sql.append(column).append(" LIKE :").append(key);
                params.addValue(key, "%" + value + "%");
                first = false;
            }
        }
        sql.append(')');
    }

    private void appendFacilities(StringBuilder sql, MapSqlParameterSource params, List<String> values) {
        if (values == null || values.isEmpty()) return;
        sql.append(" AND (");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) sql.append(" AND ");
            String key = "facility" + i;
            sql.append("CONCAT_WS(',',IFNULL(facilities,''),IFNULL(qitaxinxi,''),IFNULL(jianjie,'')) LIKE :").append(key);
            params.addValue(key, "%" + values.get(i) + "%");
        }
        sql.append(')');
    }

    private Map<String, Object> fallback(String query, int limit, Map<String, Object> result,
                                         String error, long started, String clientIp, boolean aiUsed) {
        int safeLimit = Math.max(1, Math.min(limit > 0 ? limit : properties.getMaxResults(), properties.getMaxResults()));
        List<Map<String, Object>> list = fallbackSearch(query, safeLimit);
        result.put("aiUsed", aiUsed);
        result.put("fallback", true);
        result.put("summary", StringUtils.isBlank(error) ? "AI暂不可用，已返回普通搜索结果。" : "AI暂不可用，已返回普通搜索结果。" + error);
        result.put("list", list);
        logSearch(query, aiUsed, true, false, System.currentTimeMillis() - started, list.size(), error, clientIp);
        return result;
    }

    private List<Map<String, Object>> fallbackSearch(String query, int limit) {
        List<String> terms = new ArrayList<>();
        if (StringUtils.isNotBlank(query)) {
            for (String term : query.split("[\\s,，。；;]+")) {
                if (term.length() >= 2) terms.add(term);
            }
        }
        StringBuilder sql = new StringBuilder("SELECT id,fangyuanbianhao,fangyuanmingcheng,huxing,area_value,pingfangshu,weizhi,jianjie,"
                + "chuzuleixing,zujin,zhuangxiuqingkuang,min_lease_months,campus_distance_m,available_date,facilities,"
                + "qitaxinxi,average_score,review_count FROM fangyuanxinxi WHERE sfsh='是' AND rent_status='可租'");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (!terms.isEmpty()) {
            sql.append(" AND (");
            for (int i = 0; i < terms.size(); i++) {
                if (i > 0) sql.append(" OR ");
                String key = "term" + i;
                sql.append("fangyuanmingcheng LIKE :").append(key)
                        .append(" OR weizhi LIKE :").append(key)
                        .append(" OR jianjie LIKE :").append(key)
                        .append(" OR qitaxinxi LIKE :").append(key);
                params.addValue(key, "%" + terms.get(i) + "%");
            }
            sql.append(')');
        }
        params.addValue("limit", limit);
        sql.append(" ORDER BY average_score DESC,addtime DESC LIMIT :limit");
        List<Map<String, Object>> list = namedJdbc.queryForList(sql.toString(), params);
        if (list.isEmpty()) {
            list = namedJdbc.queryForList("SELECT id,fangyuanbianhao,fangyuanmingcheng,huxing,area_value,pingfangshu,weizhi,jianjie,"
                    + "chuzuleixing,zujin,zhuangxiuqingkuang,min_lease_months,campus_distance_m,available_date,facilities,"
                    + "qitaxinxi,average_score,review_count FROM fangyuanxinxi WHERE sfsh='是' AND rent_status='可租' "
                    + "ORDER BY addtime DESC LIMIT :limit", new MapSqlParameterSource("limit", limit));
        }
        return list;
    }

    private void logSearch(String query, boolean aiUsed, boolean fallback, boolean success,
                           long latency, int resultCount, String error, String clientIp) {
        try {
            jdbcTemplate.update("INSERT INTO ai_search_log(query_text,ai_used,fallback,success,latency_ms,result_count,error_message) VALUES(?,?,?,?,?,?,?)",
                    query, aiUsed ? 1 : 0, fallback ? 1 : 0, success ? 1 : 0, (int) latency, resultCount,
                    error == null ? null : error.substring(0, Math.min(error.length(), 1000)));
        } catch (Exception ignored) {
            // Logging failure must not break the user request.
        }
    }

    private boolean allowRequest(String clientIp) {
        String key = StringUtils.isBlank(clientIp) ? "unknown" : clientIp;
        long now = System.currentTimeMillis();
        ConcurrentLinkedDeque<Long> deque = requestWindows.computeIfAbsent(key, k -> new ConcurrentLinkedDeque<>());
        while (!deque.isEmpty() && now - deque.peekFirst() > 60000) deque.pollFirst();
        if (deque.size() >= 10) return false;
        deque.addLast(now);
        return true;
    }

    private Integer boundedInt(Object value, int min, int max) {
        try {
            if (value == null || StringUtils.isBlank(String.valueOf(value))) return null;
            int number = (int) Math.round(Double.parseDouble(String.valueOf(value)));
            return Math.max(min, Math.min(max, number));
        } catch (Exception e) {
            return null;
        }
    }

    private String dateString(Object value) {
        if (value == null) return null;
        String text = String.valueOf(value).trim();
        if (text.matches("\\d{4}-\\d{2}-\\d{2}")) return text;
        return null;
    }

    private List<String> stringList(Object value, int maxItems, int maxLength) {
        List<String> result = new ArrayList<>();
        if (!(value instanceof List)) return result;
        for (Object item : (List<?>) value) {
            String text = stringValue(item);
            if (StringUtils.isBlank(text)) continue;
            text = text.trim();
            if (text.length() > maxLength) text = text.substring(0, maxLength);
            if (!result.contains(text)) result.add(text);
            if (result.size() >= maxItems) break;
        }
        return result;
    }

    private List<Map<String, Object>> asMapList(Object value) {
        if (!(value instanceof List)) return Collections.emptyList();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object item : (List<?>) value) {
            if (item instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) item;
                result.add(map);
            }
        }
        return result;
    }

    private List<?> asList(Object value) {
        return value instanceof List ? (List<?>) value : Collections.emptyList();
    }

    private Long optionalLong(Object value) {
        try {
            return value == null || StringUtils.isBlank(String.valueOf(value)) ? null : Long.valueOf(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }

    private long asLong(Object value) {
        Long number = optionalLong(value);
        return number == null ? 0L : number;
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
