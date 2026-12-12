package com.yupi.codertestbackend.controller;

import com.yupi.codertestbackend.model.dto.level.SubmitAnswerRequest;
import com.yupi.codertestbackend.model.entity.User;
import com.yupi.codertestbackend.model.entity.UserLevel;
import com.yupi.codertestbackend.model.vo.BaseResponse;
import com.yupi.codertestbackend.model.vo.ResultUtils;
import com.yupi.codertestbackend.service.AiRateLimiter;
import com.yupi.codertestbackend.service.UserLevelService;
import com.yupi.codertestbackend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * 用户关卡接口
 */
@RestController
@RequestMapping("/user-level")
@Tag(name = "用户关卡接口")
public class UserLevelController {

    @Resource
    private UserLevelService userLevelService;

    @Resource
    private UserService userService;

    @Resource
    private AiRateLimiter aiRateLimiter;

    @PostMapping("/submit")
    @Operation(summary = "提交答案")
    public BaseResponse<UserLevel> submitAnswer(@Valid @RequestBody SubmitAnswerRequest submitAnswerRequest,
                                                HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        aiRateLimiter.check(user.getId());
        UserLevel userLevel = userLevelService.submitAnswer(submitAnswerRequest, String.valueOf(user.getId()));
        return ResultUtils.success(userLevel);
    }

    @GetMapping("/history")
    @Operation(summary = "获取闯关历史")
    public BaseResponse<List<UserLevel>> getUserLevelHistory(HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        List<UserLevel> historyList = userLevelService.getUserLevelHistory(String.valueOf(user.getId()));
        return ResultUtils.success(historyList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取闯关详情")
    public BaseResponse<UserLevel> getUserLevelById(@PathVariable String id, HttpServletRequest request) {
        // 必须登录（未登录由全局异常处理器返回 40100）
        User user = userService.getLoginUser(request);
        UserLevel userLevel = userLevelService.getById(id);
        if (userLevel == null) {
            return ResultUtils.error(40400, "闯关记录不存在");
        }
        // 只能查看自己的记录；管理员可查看全部
        if (!userService.isAdmin(user) && !Objects.equals(userLevel.getUserId(), user.getId())) {
            return ResultUtils.error(40101, "无权访问该闯关记录");
        }
        return ResultUtils.success(userLevel);
    }
}
