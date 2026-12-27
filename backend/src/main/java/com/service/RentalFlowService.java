package com.service;

import com.entity.BusinessException;
import com.utils.AuthUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class RentalFlowService {
    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedJdbc;
    private final SimpleJdbcInsert appointmentInsert;
    private final SimpleJdbcInsert conversationInsert;
    private final SimpleJdbcInsert messageInsert;
    private final SimpleJdbcInsert contractInsert;
    private final SimpleJdbcInsert reviewInsert;

    public RentalFlowService(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbc = namedJdbc;
        this.appointmentInsert = new SimpleJdbcInsert(jdbcTemplate).withTableName("yuyuekanfang").usingGeneratedKeyColumns("id");
        this.conversationInsert = new SimpleJdbcInsert(jdbcTemplate).withTableName("liaotianhuihui").usingGeneratedKeyColumns("id");
        this.messageInsert = new SimpleJdbcInsert(jdbcTemplate).withTableName("liaotianxiaoxi").usingGeneratedKeyColumns("id");
        this.contractInsert = new SimpleJdbcInsert(jdbcTemplate).withTableName("hetongxinxi").usingGeneratedKeyColumns("id");
        this.reviewInsert = new SimpleJdbcInsert(jdbcTemplate).withTableName("pingjia").usingGeneratedKeyColumns("id");
    }

    @Transactional
    public Map<String, Object> createAppointment(Map<String, Object> body, HttpServletRequest request) {
        AuthUtil.requireUser(request);
        Long listingId = requiredLong(body, "fangyuanId");
        String account = AuthUtil.username(request);
        Timestamp appointmentTime = parseDateTime(requiredString(body, "yuyueriqi"), "预约时间格式应为 yyyy-MM-dd HH:mm:ss");
        Map<String, Object> listing = listing(listingId);
        if (!"是".equals(stringValue(listing.get("sfsh"))) || !"可租".equals(stringValue(listing.get("rent_status")))) {
            throw new BusinessException("该房源当前不可预约");
        }
        Integer duplicate = namedJdbc.queryForObject(
                "SELECT COUNT(1) FROM yuyuekanfang WHERE fangyuan_id=:fangyuanId AND gerenzhanghao=:account AND yuyueriqi=:time AND status IN ('待确认','已确认','已完成')",
                new MapSqlParameterSource().addValue("fangyuanId", listingId).addValue("account", account).addValue("time", appointmentTime), Integer.class);
        if (duplicate != null && duplicate > 0) {
            throw new BusinessException("同一房源、同一时间不能重复预约");
        }
        Map<String, Object> user = user(account);
        Map<String, Object> values = new HashMap<>();
        values.put("fangyuan_id", listingId);
        values.put("fangyuanbianhao", listing.get("fangyuanbianhao"));
        values.put("fangyuanmingcheng", listing.get("fangyuanmingcheng"));
        values.put("fangdongzhanghao", listing.get("fangdongzhanghao"));
        values.put("fangdongxingming", listing.get("fangdongxingming"));
        values.put("gerenzhanghao", account);
        values.put("xingming", user == null ? null : user.get("xingming"));
        values.put("lianxidianhua", user == null ? null : user.get("shoujihaoma"));
        values.put("yuyueriqi", appointmentTime);
        values.put("beizhu", stringValue(body.get("beizhu")));
        values.put("status", "待确认");
        Number id = appointmentInsert.executeAndReturnKey(values);
        trace("预约", id.longValue(), "提交预约", request, "预约时间：" + appointmentTime);
        return single("SELECT * FROM yuyuekanfang WHERE id=:id", new MapSqlParameterSource("id", id.longValue()));
    }

    @Transactional
    public Map<String, Object> auditAppointment(Long id, boolean approved, String reply, HttpServletRequest request) {
        AuthUtil.requireLandlord(request);
        Map<String, Object> row = singleForUpdate("SELECT * FROM yuyuekanfang WHERE id=:id", new MapSqlParameterSource("id", id));
        AuthUtil.requireOwner(AuthUtil.username(request), stringValue(row.get("fangdongzhanghao")));
        if (!"待确认".equals(stringValue(row.get("status")))) {
            throw new BusinessException("该预约已经处理");
        }
        if (!approved && StringUtils.isBlank(reply)) {
            throw new BusinessException("拒绝预约时必须填写原因");
        }
        namedJdbc.update("UPDATE yuyuekanfang SET status=:status, shhf=:reply, updatetime=NOW() WHERE id=:id",
                new MapSqlParameterSource().addValue("status", approved ? "已确认" : "已拒绝").addValue("reply", reply).addValue("id", id));
        trace("预约", id, approved ? "确认预约" : "拒绝预约", request, reply);
        return single("SELECT * FROM yuyuekanfang WHERE id=:id", new MapSqlParameterSource("id", id));
    }

    @Transactional
    public Map<String, Object> completeAppointment(Long id, HttpServletRequest request) {
        AuthUtil.requireLandlord(request);
        Map<String, Object> row = singleForUpdate("SELECT * FROM yuyuekanfang WHERE id=:id", new MapSqlParameterSource("id", id));
        AuthUtil.requireOwner(AuthUtil.username(request), stringValue(row.get("fangdongzhanghao")));
        if (!"已确认".equals(stringValue(row.get("status")))) {
            throw new BusinessException("只有已确认的预约可以标记完成");
        }
        namedJdbc.update("UPDATE yuyuekanfang SET status='已完成', updatetime=NOW() WHERE id=:id", new MapSqlParameterSource("id", id));
        trace("预约", id, "完成看房", request, null);
        return single("SELECT * FROM yuyuekanfang WHERE id=:id", new MapSqlParameterSource("id", id));
    }

    @Transactional
    public Map<String, Object> cancelAppointment(Long id, HttpServletRequest request) {
        Map<String, Object> row = singleForUpdate("SELECT * FROM yuyuekanfang WHERE id=:id", new MapSqlParameterSource("id", id));
        String account = AuthUtil.username(request);
        boolean userOwner = AuthUtil.isUser(request) && account.equals(stringValue(row.get("gerenzhanghao")));
        boolean landlordOwner = AuthUtil.isLandlord(request) && account.equals(stringValue(row.get("fangdongzhanghao")));
        if (!userOwner && !landlordOwner && !AuthUtil.isAdmin(request)) {
            throw new BusinessException(403, "无权取消该预约");
        }
        if (!Arrays.asList("待确认", "已确认").contains(stringValue(row.get("status")))) {
            throw new BusinessException("当前预约状态不能取消");
        }
        namedJdbc.update("UPDATE yuyuekanfang SET status='已取消', updatetime=NOW() WHERE id=:id", new MapSqlParameterSource("id", id));
        trace("预约", id, "取消预约", request, null);
        return single("SELECT * FROM yuyuekanfang WHERE id=:id", new MapSqlParameterSource("id", id));
    }

    public Map<String, Object> pageAppointments(int page, int limit, HttpServletRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        if (AuthUtil.isUser(request)) {
            where.append(" AND y.gerenzhanghao=:account ");
            params.addValue("account", AuthUtil.username(request));
        } else if (AuthUtil.isLandlord(request)) {
            where.append(" AND y.fangdongzhanghao=:account ");
            params.addValue("account", AuthUtil.username(request));
        } else if (!AuthUtil.isAdmin(request)) {
            throw new BusinessException(403, "无权查看预约");
        }
        String from = " FROM yuyuekanfang y LEFT JOIN fangyuanxinxi f ON y.fangyuan_id=f.id ";
        Integer total = namedJdbc.queryForObject("SELECT COUNT(1)" + from + where, params, Integer.class);
        params.addValue("limit", safeLimit(limit)).addValue("offset", (safePage(page) - 1) * safeLimit(limit));
        List<Map<String, Object>> list = namedJdbc.queryForList(
                "SELECT y.*, f.xiangguantupian, f.zujin, f.rent_status" + from + where + " ORDER BY y.addtime DESC LIMIT :limit OFFSET :offset", params);
        return pageData(list, total == null ? 0 : total);
    }

    @Transactional
    public Map<String, Object> openConversation(Long listingId, HttpServletRequest request) {
        AuthUtil.requireUser(request);
        Map<String, Object> listing = listing(listingId);
        String userAccount = AuthUtil.username(request);
        String landlordAccount = stringValue(listing.get("fangdongzhanghao"));
        Map<String, Object> existing = singleOrNull(
                "SELECT * FROM liaotianhuihui WHERE fangyuan_id=:fangyuanId AND gerenzhanghao=:user AND fangdongzhanghao=:landlord",
                new MapSqlParameterSource().addValue("fangyuanId", listingId).addValue("user", userAccount).addValue("landlord", landlordAccount));
        if (existing != null) {
            return existing;
        }
        Map<String, Object> values = new HashMap<>();
        values.put("huihua_no", generateNo("HH"));
        values.put("fangyuan_id", listingId);
        values.put("fangyuanbianhao", listing.get("fangyuanbianhao"));
        values.put("fangyuanmingcheng", listing.get("fangyuanmingcheng"));
        values.put("gerenzhanghao", userAccount);
        values.put("fangdongzhanghao", landlordAccount);
        values.put("status", "正常");
        Number id = conversationInsert.executeAndReturnKey(values);
        return single("SELECT * FROM liaotianhuihui WHERE id=:id", new MapSqlParameterSource("id", id.longValue()));
    }

    public Map<String, Object> pageConversations(int page, int limit, HttpServletRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        String where;
        if (AuthUtil.isUser(request)) {
            where = " WHERE gerenzhanghao=:account ";
        } else if (AuthUtil.isLandlord(request)) {
            where = " WHERE fangdongzhanghao=:account ";
        } else if (AuthUtil.isAdmin(request)) {
            where = " WHERE 1=1 ";
        } else {
            throw new BusinessException(403, "无权查看会话");
        }
        if (!AuthUtil.isAdmin(request)) params.addValue("account", AuthUtil.username(request));
        Integer total = namedJdbc.queryForObject("SELECT COUNT(1) FROM liaotianhuihui" + where, params, Integer.class);
        params.addValue("limit", safeLimit(limit)).addValue("offset", (safePage(page) - 1) * safeLimit(limit));
        List<Map<String, Object>> list = namedJdbc.queryForList("SELECT * FROM liaotianhuihui" + where + " ORDER BY COALESCE(last_time,addtime) DESC LIMIT :limit OFFSET :offset", params);
        return pageData(list, total == null ? 0 : total);
    }

    @Transactional
    public Map<String, Object> sendMessage(Long conversationId, String content, HttpServletRequest request) {
        if (StringUtils.isBlank(content)) throw new BusinessException("消息不能为空");
        content = content.trim();
        if (content.length() > 500) throw new BusinessException("消息不能超过500字");
        Map<String, Object> conversation = singleForUpdate("SELECT * FROM liaotianhuihui WHERE id=:id", new MapSqlParameterSource("id", conversationId));
        String account = AuthUtil.username(request);
        String senderTable;
        String receiver;
        String unreadColumn;
        if (AuthUtil.isUser(request) && account.equals(stringValue(conversation.get("gerenzhanghao")))) {
            senderTable = "yonghu";
            receiver = stringValue(conversation.get("fangdongzhanghao"));
            unreadColumn = "landlord_unread";
        } else if (AuthUtil.isLandlord(request) && account.equals(stringValue(conversation.get("fangdongzhanghao")))) {
            senderTable = "fangdong";
            receiver = stringValue(conversation.get("gerenzhanghao"));
            unreadColumn = "user_unread";
        } else {
            throw new BusinessException(403, "无权发送该会话消息");
        }
        Map<String, Object> values = new HashMap<>();
        values.put("huihua_id", conversationId);
        values.put("sender_table", senderTable);
        values.put("sender_account", account);
        values.put("receiver_account", receiver);
        values.put("content", content);
        values.put("is_read", 0);
        Number id = messageInsert.executeAndReturnKey(values);
        namedJdbc.update("UPDATE liaotianhuihui SET last_message=:content,last_time=NOW()," + unreadColumn + "=" + unreadColumn + "+1 WHERE id=:id",
                new MapSqlParameterSource().addValue("content", content).addValue("id", conversationId));
        return single("SELECT * FROM liaotianxiaoxi WHERE id=:id", new MapSqlParameterSource("id", id.longValue()));
    }

    public Map<String, Object> pageMessages(Long conversationId, int page, int limit, HttpServletRequest request) {
        Map<String, Object> conversation = single("SELECT * FROM liaotianhuihui WHERE id=:id", new MapSqlParameterSource("id", conversationId));
        verifyConversationParticipant(conversation, request);
        MapSqlParameterSource params = new MapSqlParameterSource("conversationId", conversationId);
        Integer total = namedJdbc.queryForObject("SELECT COUNT(1) FROM liaotianxiaoxi WHERE huihua_id=:conversationId", params, Integer.class);
        params.addValue("limit", safeLimit(limit)).addValue("offset", (safePage(page) - 1) * safeLimit(limit));
        List<Map<String, Object>> list = namedJdbc.queryForList(
                "SELECT * FROM liaotianxiaoxi WHERE huihua_id=:conversationId ORDER BY addtime ASC LIMIT :limit OFFSET :offset", params);
        return pageData(list, total == null ? 0 : total);
    }

    @Transactional
    public Map<String, Object> markConversationRead(Long conversationId, HttpServletRequest request) {
        Map<String, Object> conversation = single("SELECT * FROM liaotianhuihui WHERE id=:id", new MapSqlParameterSource("id", conversationId));
        verifyConversationParticipant(conversation, request);
        String account = AuthUtil.username(request);
        namedJdbc.update("UPDATE liaotianxiaoxi SET is_read=1 WHERE huihua_id=:id AND receiver_account=:account",
                new MapSqlParameterSource().addValue("id", conversationId).addValue("account", account));
        if (AuthUtil.isUser(request)) {
            namedJdbc.update("UPDATE liaotianhuihui SET user_unread=0 WHERE id=:id", new MapSqlParameterSource("id", conversationId));
        } else {
            namedJdbc.update("UPDATE liaotianhuihui SET landlord_unread=0 WHERE id=:id", new MapSqlParameterSource("id", conversationId));
        }
        return single("SELECT * FROM liaotianhuihui WHERE id=:id", new MapSqlParameterSource("id", conversationId));
    }

    @Transactional
    public Map<String, Object> applyOrder(Map<String, Object> body, HttpServletRequest request) {
        AuthUtil.requireUser(request);
        Long listingId = requiredLong(body, "fangyuanId");
        Long appointmentId = optionalLong(body.get("yuyueId"));
        String account = AuthUtil.username(request);
        Map<String, Object> listing = singleForUpdate("SELECT * FROM fangyuanxinxi WHERE id=:id", new MapSqlParameterSource("id", listingId));
        if (!"是".equals(stringValue(listing.get("sfsh"))) || !"可租".equals(stringValue(listing.get("rent_status")))) {
            throw new BusinessException("该房源当前不可申请");
        }
        if (appointmentId != null) {
            Map<String, Object> appointment = single("SELECT * FROM yuyuekanfang WHERE id=:id", new MapSqlParameterSource("id", appointmentId));
            if (!account.equals(stringValue(appointment.get("gerenzhanghao"))) || listingId.longValue() != asLong(appointment.get("fangyuan_id"))) {
                throw new BusinessException("预约记录与当前房源不匹配");
            }
            if (!"已完成".equals(stringValue(appointment.get("status")))) {
                throw new BusinessException("预约尚未完成，不能通过该预约提交申请");
            }
        }
        Integer activeOrders = namedJdbc.queryForObject(
                "SELECT COUNT(1) FROM dingdanxinxi WHERE fangyuan_id=:fangyuanId AND gerenzhanghao=:account AND order_status NOT IN ('已拒绝','已取消','已完成')",
                new MapSqlParameterSource().addValue("fangyuanId", listingId).addValue("account", account), Integer.class);
        if (activeOrders != null && activeOrders > 0) throw new BusinessException("你对当前房源已有处理中订单");
        Integer activeContracts = namedJdbc.queryForObject(
                "SELECT COUNT(1) FROM hetongxinxi WHERE fangyuan_id=:fangyuanId AND active_key IS NOT NULL",
                new MapSqlParameterSource("fangyuanId", listingId), Integer.class);
        if (activeContracts != null && activeContracts > 0) throw new BusinessException("该房源已进入合同流程");
        Date applicationDate = parseDate(stringValue(body.get("shenqingriqi")), LocalDate.now());
        Long orderId = System.currentTimeMillis() * 1000 + Math.abs(new Random().nextInt(999));
        Map<String, Object> values = new HashMap<>();
        values.put("id", orderId);
        values.put("fangyuan_id", listingId);
        values.put("yuyue_id", appointmentId);
        values.put("fangyuanbianhao", listing.get("fangyuanbianhao"));
        values.put("fangyuanmingcheng", listing.get("fangyuanmingcheng"));
        values.put("huxing", listing.get("huxing"));
        values.put("pingfangshu", listing.get("pingfangshu"));
        values.put("weizhi", listing.get("weizhi"));
        values.put("xiangguantupian", listing.get("xiangguantupian"));
        values.put("chuzuleixing", listing.get("chuzuleixing"));
        values.put("zujin", listing.get("zujin"));
        values.put("fangdongzhanghao", listing.get("fangdongzhanghao"));
        values.put("fangdongxingming", listing.get("fangdongxingming"));
        values.put("faburiqi", formatDate(listing.get("faburiqi")));
        values.put("lianxidianhua", listing.get("lianxidianhua"));
        values.put("gerenzhanghao", account);
        Map<String, Object> user = user(account);
        values.put("xingming", user == null ? null : user.get("xingming"));
        values.put("shenqingriqi", applicationDate);
        values.put("sfsh", "否");
        values.put("shhf", null);
        values.put("ispay", "未支付");
        values.put("order_status", "待审核");
        buildInsert("dingdanxinxi", values).execute(values);
        trace("订单", orderId, "提交租房申请", request, "关联预约：" + appointmentId);
        return single("SELECT * FROM dingdanxinxi WHERE id=:id", new MapSqlParameterSource("id", orderId));
    }

    @Transactional
    public Map<String, Object> auditOrder(Map<String, Object> body, HttpServletRequest request) {
        AuthUtil.requireLandlord(request);
        Long orderId = requiredLong(body, "id");
        boolean approved = Boolean.parseBoolean(String.valueOf(body.get("approved")));
        String reply = stringValue(body.get("shhf"));
        Map<String, Object> order = singleForUpdate("SELECT * FROM dingdanxinxi WHERE id=:id", new MapSqlParameterSource("id", orderId));
        AuthUtil.requireOwner(AuthUtil.username(request), stringValue(order.get("fangdongzhanghao")));
        if (!"待审核".equals(stringValue(order.get("order_status")))) throw new BusinessException("订单当前不可审核");
        if (!approved) {
            if (StringUtils.isBlank(reply)) throw new BusinessException("拒绝订单时必须填写原因");
            namedJdbc.update("UPDATE dingdanxinxi SET order_status='已拒绝',sfsh='否',shhf=:reply WHERE id=:id",
                    new MapSqlParameterSource().addValue("reply", reply).addValue("id", orderId));
            trace("订单", orderId, "拒绝订单", request, reply);
            return single("SELECT * FROM dingdanxinxi WHERE id=:id", new MapSqlParameterSource("id", orderId));
        }
        Long listingId = asLong(order.get("fangyuan_id"));
        singleForUpdate("SELECT * FROM fangyuanxinxi WHERE id=:id", new MapSqlParameterSource("id", listingId));
        Integer activeContracts = namedJdbc.queryForObject("SELECT COUNT(1) FROM hetongxinxi WHERE fangyuan_id=:id AND active_key IS NOT NULL",
                new MapSqlParameterSource("id", listingId), Integer.class);
        if (activeContracts != null && activeContracts > 0) throw new BusinessException("该房源已有有效合同");
        Date startDate = parseDate(stringValue(body.get("startDate")), (Date) null);
        Date endDate = parseDate(stringValue(body.get("endDate")), (Date) null);
        if (startDate == null || endDate == null || endDate.before(startDate)) throw new BusinessException("合同起止日期不正确");
        int deposit = optionalInt(body.get("yajin"), 0);
        String paymentCycle = defaultString(stringValue(body.get("paymentCycle")), "月付");
        String terms = stringValue(body.get("tiaokuan"));
        Map<String, Object> contractValues = new HashMap<>();
        contractValues.put("hetongbianhao", generateNo("HT"));
        contractValues.put("dingdan_id", orderId);
        contractValues.put("fangyuan_id", listingId);
        contractValues.put("fangyuanbianhao", order.get("fangyuanbianhao"));
        contractValues.put("fangyuanmingcheng", order.get("fangyuanmingcheng"));
        contractValues.put("fangdongzhanghao", order.get("fangdongzhanghao"));
        contractValues.put("fangdongxingming", order.get("fangdongxingming"));
        contractValues.put("gerenzhanghao", order.get("gerenzhanghao"));
        contractValues.put("xingming", order.get("xingming"));
        contractValues.put("zujin", order.get("zujin"));
        contractValues.put("yajin", deposit);
        contractValues.put("start_date", startDate);
        contractValues.put("end_date", endDate);
        contractValues.put("zhifuzhouqi", paymentCycle);
        contractValues.put("tiaokuan", terms);
        contractValues.put("zukeconfirm", "否");
        contractValues.put("fangdongconfirm", "否");
        contractValues.put("status", "待双方确认");
        contractValues.put("active_key", listingId);
        Number contractId = contractInsert.executeAndReturnKey(contractValues);
        namedJdbc.update("UPDATE dingdanxinxi SET order_status='待签约',sfsh='是',shhf=:reply,contract_id=:contractId WHERE id=:id",
                new MapSqlParameterSource().addValue("reply", reply).addValue("contractId", contractId.longValue()).addValue("id", orderId));
        namedJdbc.update("UPDATE fangyuanxinxi SET rent_status='交易中' WHERE id=:id", new MapSqlParameterSource("id", listingId));
        trace("订单", orderId, "审核通过", request, "生成合同：" + contractId.longValue());
        trace("合同", contractId.longValue(), "生成合同", request, "订单：" + orderId);
        return single("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", contractId.longValue()));
    }

    @Transactional
    public Map<String, Object> payOrder(Long orderId, HttpServletRequest request) {
        AuthUtil.requireUser(request);
        Map<String, Object> order = singleForUpdate("SELECT * FROM dingdanxinxi WHERE id=:id", new MapSqlParameterSource("id", orderId));
        AuthUtil.requireOwner(AuthUtil.username(request), stringValue(order.get("gerenzhanghao")));
        if ("已支付".equals(stringValue(order.get("ispay"))) && "租赁中".equals(stringValue(order.get("order_status")))) {
            return order;
        }
        if (!"待支付".equals(stringValue(order.get("order_status")))) throw new BusinessException("订单当前不可支付");
        Long contractId = asLong(order.get("contract_id"));
        Map<String, Object> contract = singleForUpdate("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", contractId));
        if (!"待支付".equals(stringValue(contract.get("status")))) throw new BusinessException("合同当前不可支付");
        if (!"是".equals(stringValue(contract.get("zukeconfirm"))) || !"是".equals(stringValue(contract.get("fangdongconfirm")))) {
            throw new BusinessException("合同尚未完成双方确认");
        }
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        namedJdbc.update("UPDATE hetongxinxi SET status='已生效',pay_time=:time,pay_no=:payNo,updatetime=NOW() WHERE id=:id",
                new MapSqlParameterSource().addValue("time", now).addValue("payNo", generateNo("PAY")).addValue("id", contractId));
        namedJdbc.update("UPDATE dingdanxinxi SET order_status='租赁中',ispay='已支付',pay_time=:time WHERE id=:id",
                new MapSqlParameterSource().addValue("time", now).addValue("id", orderId));
        namedJdbc.update("UPDATE fangyuanxinxi SET rent_status='已租' WHERE id=:id", new MapSqlParameterSource("id", order.get("fangyuan_id")));
        namedJdbc.update("UPDATE dingdanxinxi SET order_status='已取消',shhf='房源已出租，系统自动取消' WHERE fangyuan_id=:fangyuanId AND id<>:orderId AND order_status IN ('待审核','待签约','待支付')",
                new MapSqlParameterSource().addValue("fangyuanId", order.get("fangyuan_id")).addValue("orderId", orderId));
        trace("合同", contractId, "支付并生效", request, "订单：" + orderId);
        return single("SELECT * FROM dingdanxinxi WHERE id=:id", new MapSqlParameterSource("id", orderId));
    }

    public Map<String, Object> pageContracts(int page, int limit, HttpServletRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        if (AuthUtil.isUser(request)) {
            where.append(" AND c.gerenzhanghao=:account ");
            params.addValue("account", AuthUtil.username(request));
        } else if (AuthUtil.isLandlord(request)) {
            where.append(" AND c.fangdongzhanghao=:account ");
            params.addValue("account", AuthUtil.username(request));
        } else if (!AuthUtil.isAdmin(request)) {
            throw new BusinessException(403, "无权查看合同");
        }
        String from = " FROM hetongxinxi c LEFT JOIN dingdanxinxi d ON c.dingdan_id=d.id ";
        Integer total = namedJdbc.queryForObject("SELECT COUNT(1)" + from + where, params, Integer.class);
        params.addValue("limit", safeLimit(limit)).addValue("offset", (safePage(page) - 1) * safeLimit(limit));
        List<Map<String, Object>> list = namedJdbc.queryForList(
                "SELECT c.*,d.order_status,d.ispay" + from + where + " ORDER BY c.addtime DESC LIMIT :limit OFFSET :offset", params);
        return pageData(list, total == null ? 0 : total);
    }

    @Transactional
    public Map<String, Object> updateContract(Map<String, Object> body, HttpServletRequest request) {
        AuthUtil.requireLandlord(request);
        Long id = requiredLong(body, "id");
        Map<String, Object> contract = singleForUpdate("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
        AuthUtil.requireOwner(AuthUtil.username(request), stringValue(contract.get("fangdongzhanghao")));
        if (!"待双方确认".equals(stringValue(contract.get("status")))) throw new BusinessException("只有待双方确认的合同可以修改");
        Integer deposit = optionalInt(body.get("yajin"), asInt(contract.get("yajin")));
        Date startDate = parseDate(stringValue(body.get("startDate")), asDate(contract.get("start_date")));
        Date endDate = parseDate(stringValue(body.get("endDate")), asDate(contract.get("end_date")));
        if (endDate.before(startDate)) throw new BusinessException("合同结束日期不能早于起租日期");
        namedJdbc.update("UPDATE hetongxinxi SET yajin=:deposit,start_date=:startDate,end_date=:endDate,zhifuzhouqi=:cycle,tiaokuan=:terms,zukeconfirm='否',zukeconfirmtime=NULL,fangdongconfirm='否',fangdongconfirmtime=NULL,updatetime=NOW() WHERE id=:id",
                new MapSqlParameterSource().addValue("deposit", deposit).addValue("startDate", startDate).addValue("endDate", endDate)
                        .addValue("cycle", stringValue(body.get("zhifuzhouqi"))).addValue("terms", stringValue(body.get("tiaokuan"))).addValue("id", id));
        trace("合同", id, "修改合同", request, "双方确认状态已重置");
        return single("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
    }

    @Transactional
    public Map<String, Object> confirmContract(Long id, HttpServletRequest request) {
        Map<String, Object> contract = singleForUpdate("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
        String account = AuthUtil.username(request);
        if (AuthUtil.isUser(request) && account.equals(stringValue(contract.get("gerenzhanghao")))) {
            namedJdbc.update("UPDATE hetongxinxi SET zukeconfirm='是',zukeconfirmtime=NOW(),updatetime=NOW() WHERE id=:id", new MapSqlParameterSource("id", id));
        } else if (AuthUtil.isLandlord(request) && account.equals(stringValue(contract.get("fangdongzhanghao")))) {
            namedJdbc.update("UPDATE hetongxinxi SET fangdongconfirm='是',fangdongconfirmtime=NOW(),updatetime=NOW() WHERE id=:id", new MapSqlParameterSource("id", id));
        } else {
            throw new BusinessException(403, "无权确认该合同");
        }
        contract = single("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
        if ("是".equals(stringValue(contract.get("zukeconfirm"))) && "是".equals(stringValue(contract.get("fangdongconfirm"))) && "待双方确认".equals(stringValue(contract.get("status")))) {
            namedJdbc.update("UPDATE hetongxinxi SET status='待支付',updatetime=NOW() WHERE id=:id", new MapSqlParameterSource("id", id));
            namedJdbc.update("UPDATE dingdanxinxi SET order_status='待支付' WHERE id=:id AND order_status='待签约'", new MapSqlParameterSource("id", contract.get("dingdan_id")));
            contract = single("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
        }
        trace("合同", id, "确认合同", request, null);
        return contract;
    }

    @Transactional
    public Map<String, Object> completeContract(Long id, String reason, HttpServletRequest request) {
        AuthUtil.requireLandlord(request);
        Map<String, Object> contract = singleForUpdate("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
        AuthUtil.requireOwner(AuthUtil.username(request), stringValue(contract.get("fangdongzhanghao")));
        if (!"已生效".equals(stringValue(contract.get("status")))) throw new BusinessException("只有已生效合同可以完成");
        namedJdbc.update("UPDATE hetongxinxi SET status='已完成',wanchengtime=NOW(),active_key=NULL,updatetime=NOW() WHERE id=:id", new MapSqlParameterSource("id", id));
        namedJdbc.update("UPDATE dingdanxinxi SET order_status='已完成' WHERE id=:id", new MapSqlParameterSource("id", contract.get("dingdan_id")));
        namedJdbc.update("UPDATE fangyuanxinxi SET rent_status='可租' WHERE id=:id", new MapSqlParameterSource("id", contract.get("fangyuan_id")));
        trace("合同", id, "完成租赁", request, reason);
        return single("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
    }

    @Transactional
    public Map<String, Object> terminateContract(Long id, String reason, HttpServletRequest request) {
        Map<String, Object> contract = singleForUpdate("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
        if (!AuthUtil.isAdmin(request)) {
            AuthUtil.requireLandlord(request);
            AuthUtil.requireOwner(AuthUtil.username(request), stringValue(contract.get("fangdongzhanghao")));
        }
        if (Arrays.asList("已完成", "已终止").contains(stringValue(contract.get("status")))) throw new BusinessException("合同已经结束");
        if (StringUtils.isBlank(reason)) throw new BusinessException("终止合同时必须填写原因");
        namedJdbc.update("UPDATE hetongxinxi SET status='已终止',zhongzhireason=:reason,active_key=NULL,updatetime=NOW() WHERE id=:id",
                new MapSqlParameterSource().addValue("reason", reason).addValue("id", id));
        namedJdbc.update("UPDATE dingdanxinxi SET order_status='已取消',shhf=:reason WHERE id=:id",
                new MapSqlParameterSource().addValue("reason", reason).addValue("id", contract.get("dingdan_id")));
        namedJdbc.update("UPDATE fangyuanxinxi SET rent_status='可租' WHERE id=:id", new MapSqlParameterSource("id", contract.get("fangyuan_id")));
        trace("合同", id, "终止合同", request, reason);
        return single("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
    }

    public Map<String, Object> pageReviews(int page, int limit, HttpServletRequest request) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        if (AuthUtil.isUser(request)) {
            where.append(" AND p.gerenzhanghao=:account ");
            params.addValue("account", AuthUtil.username(request));
        } else if (AuthUtil.isLandlord(request)) {
            where.append(" AND p.fangdongzhanghao=:account ");
            params.addValue("account", AuthUtil.username(request));
        } else if (!AuthUtil.isAdmin(request)) {
            throw new BusinessException(403, "无权查看评价");
        }
        String from = " FROM pingjia p LEFT JOIN hetongxinxi c ON p.hetong_id=c.id LEFT JOIN fangyuanxinxi f ON p.fangyuan_id=f.id ";
        Integer total = namedJdbc.queryForObject("SELECT COUNT(1)" + from + where, params, Integer.class);
        params.addValue("limit", safeLimit(limit)).addValue("offset", (safePage(page) - 1) * safeLimit(limit));
        List<Map<String, Object>> list = namedJdbc.queryForList(
                "SELECT p.*,c.hetongbianhao,f.fangyuanmingcheng,f.xiangguantupian" + from + where + " ORDER BY p.addtime DESC LIMIT :limit OFFSET :offset", params);
        return pageData(list, total == null ? 0 : total);
    }

    @Transactional
    public Map<String, Object> addReview(Map<String, Object> body, HttpServletRequest request) {
        AuthUtil.requireUser(request);
        Long contractId = requiredLong(body, "contractId");
        Map<String, Object> contract = single("SELECT * FROM hetongxinxi WHERE id=:id", new MapSqlParameterSource("id", contractId));
        AuthUtil.requireOwner(AuthUtil.username(request), stringValue(contract.get("gerenzhanghao")));
        if (!"已完成".equals(stringValue(contract.get("status")))) throw new BusinessException("只有已完成合同可以评价");
        Integer exists = namedJdbc.queryForObject("SELECT COUNT(1) FROM pingjia WHERE hetong_id=:id", new MapSqlParameterSource("id", contractId), Integer.class);
        if (exists != null && exists > 0) throw new BusinessException("该合同已经评价");
        int score = optionalInt(body.get("score"), 0);
        String content = stringValue(body.get("content"));
        if (score < 1 || score > 5 || StringUtils.isBlank(content)) throw new BusinessException("评分应为1至5分，评价内容不能为空");
        Map<String, Object> values = new HashMap<>();
        values.put("hetong_id", contractId);
        values.put("dingdan_id", contract.get("dingdan_id"));
        values.put("fangyuan_id", contract.get("fangyuan_id"));
        values.put("gerenzhanghao", contract.get("gerenzhanghao"));
        values.put("fangdongzhanghao", contract.get("fangdongzhanghao"));
        values.put("score", score);
        values.put("content", content.length() > 1000 ? content.substring(0, 1000) : content);
        values.put("status", "待审核");
        Number id = reviewInsert.executeAndReturnKey(values);
        trace("评价", id.longValue(), "提交评价", request, null);
        return single("SELECT * FROM pingjia WHERE id=:id", new MapSqlParameterSource("id", id.longValue()));
    }

    @Transactional
    public Map<String, Object> auditReview(Long id, String status, HttpServletRequest request) {
        AuthUtil.requireAdmin(request);
        if (!Arrays.asList("已发布", "已隐藏").contains(status)) throw new BusinessException("评价审核状态不正确");
        Map<String, Object> review = single("SELECT * FROM pingjia WHERE id=:id", new MapSqlParameterSource("id", id));
        namedJdbc.update("UPDATE pingjia SET status=:status,updatetime=NOW() WHERE id=:id",
                new MapSqlParameterSource().addValue("status", status).addValue("id", id));
        recalculateListingScore(asLong(review.get("fangyuan_id")));
        trace("评价", id, "审核评价", request, status);
        return single("SELECT * FROM pingjia WHERE id=:id", new MapSqlParameterSource("id", id));
    }

    @Transactional
    public Map<String, Object> replyReview(Long id, String reply, HttpServletRequest request) {
        AuthUtil.requireLandlord(request);
        Map<String, Object> review = single("SELECT * FROM pingjia WHERE id=:id", new MapSqlParameterSource("id", id));
        AuthUtil.requireOwner(AuthUtil.username(request), stringValue(review.get("fangdongzhanghao")));
        if (StringUtils.isBlank(reply)) throw new BusinessException("回复内容不能为空");
        namedJdbc.update("UPDATE pingjia SET landlordreply=:reply,replytime=NOW(),updatetime=NOW() WHERE id=:id",
                new MapSqlParameterSource().addValue("reply", reply.length() > 1000 ? reply.substring(0, 1000) : reply).addValue("id", id));
        trace("评价", id, "房东回复评价", request, null);
        return single("SELECT * FROM pingjia WHERE id=:id", new MapSqlParameterSource("id", id));
    }

    public Map<String, Object> dashboard(HttpServletRequest request) {
        AuthUtil.requireAdmin(request);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("listingTotal", count("SELECT COUNT(1) FROM fangyuanxinxi"));
        data.put("rentedTotal", count("SELECT COUNT(1) FROM fangyuanxinxi WHERE rent_status='已租'"));
        data.put("appointmentTotal", count("SELECT COUNT(1) FROM yuyuekanfang"));
        data.put("appointmentCompleted", count("SELECT COUNT(1) FROM yuyuekanfang WHERE status='已完成'"));
        data.put("orderTotal", count("SELECT COUNT(1) FROM dingdanxinxi"));
        data.put("orderCompleted", count("SELECT COUNT(1) FROM dingdanxinxi WHERE order_status='已完成'"));
        data.put("contractActive", count("SELECT COUNT(1) FROM hetongxinxi WHERE status='已生效'"));
        data.put("contractCompleted", count("SELECT COUNT(1) FROM hetongxinxi WHERE status='已完成'"));
        data.put("reviewPublished", count("SELECT COUNT(1) FROM pingjia WHERE status='已发布'"));
        data.put("averageScore", jdbcTemplate.queryForObject("SELECT COALESCE(AVG(score),0) FROM pingjia WHERE status='已发布'", Double.class));
        data.put("aiTotal", count("SELECT COUNT(1) FROM ai_search_log"));
        data.put("aiFallback", count("SELECT COUNT(1) FROM ai_search_log WHERE fallback=1"));
        data.put("rentDistribution", namedJdbc.queryForList("SELECT CASE WHEN zujin<1500 THEN '1500以下' WHEN zujin<3000 THEN '1500-2999' WHEN zujin<5000 THEN '3000-4999' ELSE '5000以上' END name,COUNT(1) value FROM fangyuanxinxi GROUP BY name ORDER BY name", new MapSqlParameterSource()));
        data.put("hotLocations", namedJdbc.queryForList("SELECT weizhi name,COUNT(1) value FROM fangyuanxinxi GROUP BY weizhi ORDER BY value DESC LIMIT 5", new MapSqlParameterSource()));
        return data;
    }

    private void recalculateListingScore(Long listingId) {
        namedJdbc.update("UPDATE fangyuanxinxi SET average_score=(SELECT COALESCE(AVG(score),0) FROM pingjia WHERE fangyuan_id=:id AND status='已发布'),review_count=(SELECT COUNT(1) FROM pingjia WHERE fangyuan_id=:id AND status='已发布') WHERE id=:id",
                new MapSqlParameterSource("id", listingId));
    }

    private Map<String, Object> listing(Long id) {
        return single("SELECT * FROM fangyuanxinxi WHERE id=:id", new MapSqlParameterSource("id", id));
    }

    private Map<String, Object> user(String account) {
        List<Map<String, Object>> rows = namedJdbc.queryForList("SELECT * FROM yonghu WHERE gerenzhanghao=:account LIMIT 1", new MapSqlParameterSource("account", account));
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Map<String, Object> single(String sql, MapSqlParameterSource params) {
        List<Map<String, Object>> rows = namedJdbc.queryForList(sql, params);
        if (rows.isEmpty()) throw new BusinessException(404, "数据不存在");
        return rows.get(0);
    }

    private Map<String, Object> singleOrNull(String sql, MapSqlParameterSource params) {
        List<Map<String, Object>> rows = namedJdbc.queryForList(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Map<String, Object> singleForUpdate(String sql, MapSqlParameterSource params) {
        List<Map<String, Object>> rows = namedJdbc.queryForList(sql + " FOR UPDATE", params);
        if (rows.isEmpty()) throw new BusinessException(404, "数据不存在");
        return rows.get(0);
    }

    private void verifyConversationParticipant(Map<String, Object> conversation, HttpServletRequest request) {
        String account = AuthUtil.username(request);
        boolean allowed = AuthUtil.isAdmin(request)
                || (AuthUtil.isUser(request) && account.equals(stringValue(conversation.get("gerenzhanghao"))))
                || (AuthUtil.isLandlord(request) && account.equals(stringValue(conversation.get("fangdongzhanghao"))));
        if (!allowed) throw new BusinessException(403, "无权查看该会话");
    }

    private void trace(String bizType, Long bizId, String action, HttpServletRequest request, String remark) {
        namedJdbc.update("INSERT INTO business_trace(biz_type,biz_id,action,operator_role,operator_name,remark) VALUES(:type,:id,:action,:role,:name,:remark)",
                new MapSqlParameterSource().addValue("type", bizType).addValue("id", bizId).addValue("action", action)
                        .addValue("role", AuthUtil.role(request)).addValue("name", AuthUtil.username(request)).addValue("remark", remark));
    }

    private SimpleJdbcInsert buildInsert(String table, Map<String, Object> values) {
        SimpleJdbcInsert insert = new SimpleJdbcInsert(jdbcTemplate).withTableName(table);
        insert.usingColumns(values.keySet().toArray(new String[0]));
        return insert;
    }

    private int count(String sql) {
        Integer value = jdbcTemplate.queryForObject(sql, Integer.class);
        return value == null ? 0 : value;
    }

    private Map<String, Object> pageData(List<Map<String, Object>> list, int total) {
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total);
        return data;
    }

    private int safePage(int page) { return Math.max(page, 1); }
    private int safeLimit(int limit) { return Math.max(1, Math.min(limit, 50)); }
    private String stringValue(Object value) { return value == null ? null : String.valueOf(value); }
    private String defaultString(String value, String fallback) { return StringUtils.isBlank(value) ? fallback : value; }
    private int asInt(Object value) { return value == null ? 0 : Integer.parseInt(String.valueOf(value)); }
    private long asLong(Object value) { return value == null ? 0L : Long.parseLong(String.valueOf(value)); }
    private int optionalInt(Object value, int fallback) { return value == null || StringUtils.isBlank(String.valueOf(value)) ? fallback : Integer.parseInt(String.valueOf(value)); }
    private Long optionalLong(Object value) { return value == null || StringUtils.isBlank(String.valueOf(value)) ? null : Long.parseLong(String.valueOf(value)); }
    private Date asDate(Object value) { return value instanceof Date ? (Date) value : Date.valueOf(String.valueOf(value).substring(0, 10)); }

    private Long requiredLong(Map<String, Object> body, String key) {
        Long value = optionalLong(body.get(key));
        if (value == null) throw new BusinessException("缺少参数：" + key);
        return value;
    }

    private String requiredString(Map<String, Object> body, String key) {
        String value = stringValue(body.get(key));
        if (StringUtils.isBlank(value)) throw new BusinessException("缺少参数：" + key);
        return value;
    }

    private Date parseDate(String value, Date fallback) {
        if (StringUtils.isBlank(value)) return fallback;
        try { return Date.valueOf(value.substring(0, 10)); }
        catch (Exception e) { throw new BusinessException("日期格式应为 yyyy-MM-dd"); }
    }

    private Date parseDate(String value, LocalDate fallback) {
        if (StringUtils.isBlank(value) && fallback != null) return Date.valueOf(fallback);
        return parseDate(value, (Date) null);
    }

    private Timestamp parseDateTime(String value, String message) {
        if (StringUtils.isBlank(value)) throw new BusinessException(message);
        try { return Timestamp.valueOf(value.replace('T', ' ').trim()); }
        catch (Exception e) { throw new BusinessException(message); }
    }

    private String formatDate(Object value) {
        if (value == null) return null;
        String text = String.valueOf(value);
        return text.substring(0, Math.min(10, text.length()));
    }

    private String generateNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + String.format("%04d", new Random().nextInt(10000));
    }
}
