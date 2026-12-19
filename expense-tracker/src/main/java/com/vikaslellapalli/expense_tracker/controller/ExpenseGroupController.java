package com.vikaslellapalli.expense_tracker.controller;

import com.vikaslellapalli.expense_tracker.dto.*;
import com.vikaslellapalli.expense_tracker.entity.ExpenseGroup;
import com.vikaslellapalli.expense_tracker.entity.GroupMembership;
import com.vikaslellapalli.expense_tracker.service.ExpenseGroupService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class ExpenseGroupController {
    private final ExpenseGroupService groupService;

    public ExpenseGroupController(ExpenseGroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    public ResponseEntity<GroupResponse> createGroup(
            @RequestBody CreateGroupRequest request) {
        ExpenseGroup group =
                groupService.createGroup(request.name(), request.description());

        GroupResponse response = new GroupResponse(
                group.getId(),
                group.getName(),
                group.getDescription(),
                group.getCreatedAt()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{groupId}/members")
    public ResponseEntity<GroupMembershipResponse> addMember(
            @PathVariable Long groupId,
            @RequestBody AddMemberRequest request) {
        GroupMembership membership =
                groupService.addMember(groupId, request.userId());

        GroupMembershipResponse response = new GroupMembershipResponse(
                membership.getId(),
                request.userId(),
                groupId,
                membership.getJoinedAt()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<GroupResponse> getGroups() {
        return groupService.getAllGroups()
                .stream()
                .map(group -> new GroupResponse(
                        group.getId(),
                        group.getName(),
                        group.getDescription(),
                        group.getCreatedAt()
                ))
                .toList();
    }

    @GetMapping("/{groupId}/members")
    public List<GroupMemberResponse> getMembers(@PathVariable Long groupId) {
        return groupService.getMembers(groupId);
    }
}
