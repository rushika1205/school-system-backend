
package com.schoolportal.studentSection.CheckInOut.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.schoolportal.studentSection.CheckInOut.Entity.CheckInOut;
import com.schoolportal.studentSection.CheckInOut.DTO.CheckInOutRequest;
import com.schoolportal.studentSection.CheckInOut.Service.CheckInOutService;

@RestController
@RequestMapping("/api/clockinout")
public class CheckInOutController {

    private final CheckInOutService service;

    public CheckInOutController(CheckInOutService service) {
        this.service = service;
    }

    @PostMapping("/clock-in")
    public ResponseEntity<CheckInOut> clockIn(
            @RequestBody CheckInOutRequest request) {

        return ResponseEntity.ok(
                service.clockIn(request.getEmail())
        );
    }

    @PostMapping("/clock-out")
    public ResponseEntity<CheckInOut> clockOut(
            @RequestBody CheckInOutRequest request) {

        return ResponseEntity.ok(
                service.clockOut(request.getEmail())
        );
    }

    @GetMapping("/history/{email}")
    public ResponseEntity<List<CheckInOut>> getAttendanceHistory(
            @PathVariable String email) {

        return ResponseEntity.ok(
                service.getAttendanceHistory(email)
        );
    }
}
