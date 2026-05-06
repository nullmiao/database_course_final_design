package com.edu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.edu.common.*;
import com.edu.entity.*;
import com.edu.service.AnnouncementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告控制器
 * 所有角色均可查看公告，教师和管理员可以发布
 */
@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    /**
     * 获取所有公共公告
     */
    @GetMapping
    public Result<List<Announcement>> getAllAnnouncements() {
        // 获取所有角色可见的公告
        List<Announcement> announcements = announcementService.list(
                new LambdaQueryWrapper<Announcement>()
                        .eq(Announcement::getTargetRole, "ALL")
                        .orderByDesc(Announcement::getPublishTime));
        return Result.success(announcements);
    }

    /**
     * 根据角色获取公告
     */
    @GetMapping("/role")
    public Result<List<Announcement>> getAnnouncementsByRole() {
        String role = UserContext.getRole();
        if (role == null) {
            return Result.success(announcementService.list(
                    new LambdaQueryWrapper<Announcement>()
                            .eq(Announcement::getTargetRole, "ALL")
                            .orderByDesc(Announcement::getPublishTime)));
        }

        List<Announcement> announcements = announcementService.list(
                new LambdaQueryWrapper<Announcement>()
                        .and(w -> w.eq(Announcement::getTargetRole, "ALL")
                                .or()
                                .eq(Announcement::getTargetRole, role))
                        .orderByDesc(Announcement::getPublishTime));
        return Result.success(announcements);
    }

    /**
     * 获取公告详情
     */
    @GetMapping("/{announcementId}")
    public Result<Announcement> getAnnouncement(@PathVariable Long announcementId) {
        Announcement announcement = announcementService.getById(announcementId);
        if (announcement == null) {
            return Result.fail(ResultCode.NOT_FOUND, "公告不存在");
        }
        return Result.success(announcement);
    }

    /**
     * 教师发布公告
     */
    @PostMapping("/teacher")
    @RequiredRole("TEACHER")
    public Result<Void> publishByTeacher(@RequestBody Announcement announcement) {
        announcement.setPublisherId(UserContext.getUserId());
        announcement.setPublisherRole("TEACHER");
        if (announcement.getTargetRole() == null) {
            announcement.setTargetRole("ALL");
        }
        announcementService.save(announcement);
        return Result.success("发布公告成功", null);
    }

    /**
     * 管理员发布公告
     */
    @PostMapping("/admin")
    @RequiredRole("ADMIN")
    public Result<Void> publishByAdmin(@RequestBody Announcement announcement) {
        announcement.setPublisherId(UserContext.getUserId());
        announcement.setPublisherRole("ADMIN");
        if (announcement.getTargetRole() == null) {
            announcement.setTargetRole("ALL");
        }
        announcementService.save(announcement);
        return Result.success("发布公告成功", null);
    }
}