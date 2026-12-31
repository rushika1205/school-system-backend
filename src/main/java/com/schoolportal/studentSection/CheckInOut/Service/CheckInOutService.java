
package com.schoolportal.studentSection.CheckInOut.Service;

import com.schoolportal.studentSection.CheckInOut.Entity.CheckInOut;
import java.util.List;

public interface CheckInOutService {

    CheckInOut clockIn(String email);

    CheckInOut clockOut(String email);

    List<CheckInOut> getAttendanceHistory(String email);
}
