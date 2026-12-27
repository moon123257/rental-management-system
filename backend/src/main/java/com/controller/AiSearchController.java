package com.controller;

import com.annotation.IgnoreAuth;
import com.service.AiSearchService;
import com.utils.R;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiSearchController {
    @Autowired
    private AiSearchService aiSearchService;

    @IgnoreAuth
    @PostMapping("/rental-search")
    public R rentalSearch(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        String query = body.get("query") == null ? "" : String.valueOf(body.get("query"));
        int limit = 10;
        try {
            if (body.get("limit") != null) {
                limit = Integer.parseInt(String.valueOf(body.get("limit")));
            }
        } catch (Exception ignored) {
            limit = 10;
        }
        return R.ok().put("data", aiSearchService.search(query, limit, clientIp(request)));
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.isNotBlank(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
