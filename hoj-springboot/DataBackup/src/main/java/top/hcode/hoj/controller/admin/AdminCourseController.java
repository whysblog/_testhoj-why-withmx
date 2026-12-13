package top.hcode.hoj.controller.admin;

import cn.hutool.json.JSONObject;
import org.apache.shiro.authz.annotation.Logical;
import org.apache.shiro.authz.annotation.RequiresAuthentication;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import top.hcode.hoj.common.exception.StatusFailException;
import top.hcode.hoj.common.result.CommonResult;
import top.hcode.hoj.manager.course.AdminCourseManager;
import top.hcode.hoj.pojo.entity.course.Course;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/api/admin/course")
@RequiresAuthentication
@RequiresRoles(value = {"root", "admin", "problem_admin"}, logical = Logical.OR)
public class AdminCourseController {

    @Resource private AdminCourseManager manager;

    @GetMapping("/list")
    public CommonResult<List<Course>> list() { return CommonResult.successResponse(manager.list()); }

    @PostMapping("")
    public CommonResult<Course> save(@RequestBody Course c) {
        try { return CommonResult.successResponse(manager.save(c)); }
        catch (StatusFailException e) { return CommonResult.errorResponse(e.getMessage()); }
    }

    @DeleteMapping("")
    public CommonResult<Void> delete(@RequestParam Long cid) { manager.delete(cid); return CommonResult.successResponse(); }

    @GetMapping("/outline")
    public CommonResult<JSONObject> outline(@RequestParam Long cid) { return CommonResult.successResponse(manager.getOutline(cid)); }

    @PostMapping("/outline")
    public CommonResult<Void> saveOutline(@RequestParam Long cid, @RequestBody List<Map<String, Object>> sections) {
        try { manager.saveOutline(cid, sections); return CommonResult.successResponse(); }
        catch (StatusFailException e) { return CommonResult.errorResponse(e.getMessage()); }
    }

    @GetMapping("/members")
    public CommonResult<List<JSONObject>> members(@RequestParam Long cid) { return CommonResult.successResponse(manager.members(cid)); }

    /** body: {cid, usernames:[...], expireTime:"yyyy-MM-dd HH:mm:ss"(可空)} */
    @PostMapping("/assign")
    public CommonResult<JSONObject> assign(@RequestBody Map<String, Object> body) {
        try {
            @SuppressWarnings("unchecked") List<String> names = (List<String>) body.get("usernames");
            Date exp = null;
            Object e = body.get("expireTime");
            if (e != null && !String.valueOf(e).isEmpty()) {
                exp = cn.hutool.core.date.DateUtil.parse(String.valueOf(e));
            }
            return CommonResult.successResponse(manager.assign(Long.valueOf(String.valueOf(body.get("cid"))), names, exp));
        } catch (StatusFailException ex) { return CommonResult.errorResponse(ex.getMessage()); }
    }

    @DeleteMapping("/member")
    public CommonResult<Void> revoke(@RequestParam Long cid, @RequestParam String uid) {
        manager.revoke(cid, uid); return CommonResult.successResponse();
    }
}