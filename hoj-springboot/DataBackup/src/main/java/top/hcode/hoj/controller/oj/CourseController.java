package top.hcode.hoj.controller.oj;

import cn.hutool.json.JSONObject;
import org.apache.shiro.authz.annotation.RequiresAuthentication;
import org.springframework.web.bind.annotation.*;
import top.hcode.hoj.annotation.AnonApi;
import top.hcode.hoj.common.exception.StatusFailException;
import top.hcode.hoj.common.exception.StatusForbiddenException;
import top.hcode.hoj.common.result.CommonResult;
import top.hcode.hoj.common.result.ResultStatus;
import top.hcode.hoj.manager.course.CourseManager;
import top.hcode.hoj.pojo.entity.course.CourseLesson;
import top.hcode.hoj.pojo.vo.ProblemVO;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Resource private CourseManager courseManager;

    @GetMapping("/list")
    @AnonApi
    public CommonResult<List<JSONObject>> list(@RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String level) {
        return CommonResult.successResponse(courseManager.getCourseList(keyword, level));
    }

    @GetMapping("/detail")
    @AnonApi
    public CommonResult<JSONObject> detail(@RequestParam Long cid) {
        try { return CommonResult.successResponse(courseManager.getCourseDetail(cid)); }
        catch (StatusFailException e) { return CommonResult.errorResponse(e.getMessage()); }
    }

    @PostMapping("/enroll")
    @RequiresAuthentication
    public CommonResult<Void> enroll(@RequestParam Long cid) {
        try { courseManager.enroll(cid); return CommonResult.successResponse(); }
        catch (StatusFailException e) { return CommonResult.errorResponse(e.getMessage()); }
        catch (StatusForbiddenException e) { return CommonResult.errorResponse(e.getMessage(), ResultStatus.FORBIDDEN); }
    }

    @GetMapping("/my")
    @RequiresAuthentication
    public CommonResult<List<JSONObject>> my() {
        return CommonResult.successResponse(courseManager.getMyCourses());
    }

    @GetMapping("/lesson")
    @RequiresAuthentication
    public CommonResult<CourseLesson> lesson(@RequestParam Long lid) {
        try { return CommonResult.successResponse(courseManager.getLesson(lid)); }
        catch (StatusFailException e) { return CommonResult.errorResponse(e.getMessage()); }
        catch (StatusForbiddenException e) { return CommonResult.errorResponse(e.getMessage(), ResultStatus.FORBIDDEN); }
    }

    @GetMapping("/lesson/problems")
    @RequiresAuthentication
    public CommonResult<List<ProblemVO>> problems(@RequestParam Long lid) {
        try { return CommonResult.successResponse(courseManager.getLessonProblems(lid)); }
        catch (StatusFailException e) { return CommonResult.errorResponse(e.getMessage()); }
        catch (StatusForbiddenException e) { return CommonResult.errorResponse(e.getMessage(), ResultStatus.FORBIDDEN); }
    }

    @PostMapping("/lesson/finish")
    @RequiresAuthentication
    public CommonResult<Void> finish(@RequestParam Long lid) {
        try { courseManager.finishLesson(lid); return CommonResult.successResponse(); }
        catch (StatusFailException e) { return CommonResult.errorResponse(e.getMessage()); }
        catch (StatusForbiddenException e) { return CommonResult.errorResponse(e.getMessage(), ResultStatus.FORBIDDEN); }
    }
}