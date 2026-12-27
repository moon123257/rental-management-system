package com.controller;

import com.service.RentalFlowService;
import com.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
public class RentalFlowController {
    @Autowired
    private RentalFlowService rentalFlowService;

    @GetMapping("/yuyuekanfang/list")
    public R appointmentPage(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int limit,
                             HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.pageAppointments(page, limit, request));
    }

    @PostMapping("/yuyuekanfang/add")
    public R appointmentAdd(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.createAppointment(body, request));
    }

    @PostMapping("/yuyuekanfang/audit")
    public R appointmentAudit(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        boolean approved = Boolean.parseBoolean(String.valueOf(body.get("approved")));
        String reply = body.get("shhf") == null ? null : String.valueOf(body.get("shhf"));
        return R.ok().put("data", rentalFlowService.auditAppointment(id, approved, reply, request));
    }

    @PostMapping("/yuyuekanfang/complete")
    public R appointmentComplete(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        return R.ok().put("data", rentalFlowService.completeAppointment(id, request));
    }

    @PostMapping("/yuyuekanfang/cancel")
    public R appointmentCancel(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        return R.ok().put("data", rentalFlowService.cancelAppointment(id, request));
    }

    @GetMapping("/liaotian/conversations")
    public R conversationPage(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "20") int limit,
                              HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.pageConversations(page, limit, request));
    }

    @PostMapping("/liaotian/open")
    public R conversationOpen(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long listingId = Long.valueOf(String.valueOf(body.get("fangyuanId")));
        return R.ok().put("data", rentalFlowService.openConversation(listingId, request));
    }

    @GetMapping("/liaotian/history")
    public R conversationHistory(@RequestParam Long conversationId,
                                 @RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "50") int limit,
                                 HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.pageMessages(conversationId, page, limit, request));
    }

    @PostMapping("/liaotian/send")
    public R conversationSend(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long conversationId = Long.valueOf(String.valueOf(body.get("conversationId")));
        String content = body.get("content") == null ? null : String.valueOf(body.get("content"));
        return R.ok().put("data", rentalFlowService.sendMessage(conversationId, content, request));
    }

    @PostMapping("/liaotian/read")
    public R conversationRead(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long conversationId = Long.valueOf(String.valueOf(body.get("conversationId")));
        return R.ok().put("data", rentalFlowService.markConversationRead(conversationId, request));
    }

    @PostMapping("/dingdanxinxi/apply")
    public R orderApply(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.applyOrder(body, request));
    }

    @PostMapping("/dingdanxinxi/audit")
    public R orderAudit(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.auditOrder(body, request));
    }

    @PostMapping("/dingdanxinxi/pay")
    public R orderPay(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        return R.ok().put("data", rentalFlowService.payOrder(id, request));
    }

    @GetMapping("/hetongxinxi/list")
    public R contractPage(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int limit,
                          HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.pageContracts(page, limit, request));
    }

    @PostMapping("/hetongxinxi/update")
    public R contractUpdate(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.updateContract(body, request));
    }

    @PostMapping("/hetongxinxi/confirm")
    public R contractConfirm(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        return R.ok().put("data", rentalFlowService.confirmContract(id, request));
    }

    @PostMapping("/hetongxinxi/complete")
    public R contractComplete(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        String reason = body.get("reason") == null ? null : String.valueOf(body.get("reason"));
        return R.ok().put("data", rentalFlowService.completeContract(id, reason, request));
    }

    @PostMapping("/hetongxinxi/terminate")
    public R contractTerminate(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        String reason = body.get("reason") == null ? null : String.valueOf(body.get("reason"));
        return R.ok().put("data", rentalFlowService.terminateContract(id, reason, request));
    }

    @GetMapping("/pingjia/list")
    public R reviewPage(@RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "10") int limit,
                        HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.pageReviews(page, limit, request));
    }

    @PostMapping("/pingjia/add")
    public R reviewAdd(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.addReview(body, request));
    }

    @PostMapping("/pingjia/reply")
    public R reviewReply(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        String reply = body.get("reply") == null ? null : String.valueOf(body.get("reply"));
        return R.ok().put("data", rentalFlowService.replyReview(id, reply, request));
    }

    @PostMapping("/pingjia/audit")
    public R reviewAudit(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long id = Long.valueOf(String.valueOf(body.get("id")));
        String status = String.valueOf(body.get("status"));
        return R.ok().put("data", rentalFlowService.auditReview(id, status, request));
    }

    @GetMapping("/business/dashboard")
    public R dashboard(HttpServletRequest request) {
        return R.ok().put("data", rentalFlowService.dashboard(request));
    }
}
