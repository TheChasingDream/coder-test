package com.yupi.codertestbackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.codertestbackend.model.dto.level.GenerateLevelRequest;
import com.yupi.codertestbackend.model.entity.Level;
import com.yupi.codertestbackend.model.entity.User;
import com.yupi.codertestbackend.model.enums.LevelPriorityEnum;
import com.yupi.codertestbackend.model.vo.BaseResponse;
import com.yupi.codertestbackend.model.vo.ResultUtils;
import com.yupi.codertestbackend.service.AiRateLimiter;
import com.yupi.codertestbackend.service.LevelService;
import com.yupi.codertestbackend.service.UserService;
import com.yupi.codertestbackend.service.ai.LevelStreamingAiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * 关卡接口
 */
@RestController
@RequestMapping("/level")
@Tag(name = "关卡接口")
public class LevelController {

    @Resource
    private LevelService levelService;

    @Resource
    private UserService userService;

    @Resource
    private AiRateLimiter aiRateLimiter;

    @Resource
    private LevelStreamingAiService levelStreamingAiService;

    @PostMapping("/generate")
    @Operation(summary = "生成关卡")
    public BaseResponse<Level> generateLevel(@RequestBody GenerateLevelRequest generateLevelRequest,
                                             HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        aiRateLimiter.check(user.getId());

        Integer salary = generateLevelRequest.getSalary();
        if (salary == null) {
            salary = user.getSalary();
        }

        String direction = generateLevelRequest.getDirection();
        Level level = levelService.generateLevel(salary, direction);
        return ResultUtils.success(level);
    }

    @GetMapping(value = "/generate/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "AI 实时讲解（流式 SSE）")
    public Flux<String> generateLevelStream(@RequestParam(required = false) Integer salary,
                                            @RequestParam(required = false) String direction,
                                            HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        aiRateLimiter.check(user.getId());
        Integer s = salary != null ? salary : user.getSalary();
        String d = (direction == null || direction.isBlank()) ? "全栈开发" : direction;
        String userMessage = "当前薪资：" + s + "，学习方向：" + d;
        return levelStreamingAiService.stream(userMessage);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取关卡详情")
    public BaseResponse<Level> getLevelById(@PathVariable String id) {
        Level level = levelService.getById(id);
        if (level == null) {
            return ResultUtils.error(40400, "关卡不存在");
        }
        return ResultUtils.success(level);
    }

    @GetMapping("/featured")
    @Operation(summary = "分页获取精选关卡列表")
    public BaseResponse<Page<Level>> getFeaturedLevels(@RequestParam(defaultValue = "1") long current,
                                                       @RequestParam(defaultValue = "10") long pageSize) {
        QueryWrapper<Level> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("priority", LevelPriorityEnum.FEATURED.getValue());
        queryWrapper.orderByDesc("priority", "createTime");

        Page<Level> levelPage = levelService.page(new Page<>(current, pageSize), queryWrapper);
        return ResultUtils.success(levelPage);
    }
}
