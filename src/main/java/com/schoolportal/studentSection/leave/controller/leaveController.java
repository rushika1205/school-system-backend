package com.schoolportal.studentSection.leave.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.schoolportal.studentSection.leave.leave;
import com.schoolportal.studentSection.leave.dto.leaverequest;
import com.schoolportal.studentSection.leave.service.leaveservice;
import com.schoolportal.studentSection.CheckInOut.Entity.UserRole;

@RestController
@RequestMapping("/api/leave")

public class leaveController {


        private final leaveservice leaveserv;

        public leaveController(leaveservice leaveserv) {
            this.leaveserv = leaveserv;
        }


        @PostMapping("/apply")
        public leave applyForLeave(@RequestBody leaverequest request) {

            return leaveserv.applyForLeave(request);
        }


        @GetMapping("/pending/{role}")
        public List<leave> getPendingLeaves(@PathVariable UserRole role) {

            return leaveserv.getPendingLeaves(role);
        }


        @GetMapping("/history/{email}")
        public List<leave> getLeaveHistory(@PathVariable String email) {

            return leaveserv.getLeaveHistory(email);
        }


        @PutMapping("/{id}/status")
        public leave updateLeaveStatus(
                @PathVariable String id,
                @RequestParam UserRole approverRole,
                @RequestParam String status) {

            return leaveserv.updateLeaveStatus(
                    id, approverRole, status);
        }

}
