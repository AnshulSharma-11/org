package com.orgpluse.auth.services;

import com.orgpluse.auth.dto.AdminLoginResponse;
import com.orgpluse.auth.dto.EmployeeLoginResponse;
import com.orgpluse.auth.entities.Admin;
import com.orgpluse.auth.repositories.AdminRepository;
import com.orgpluse.entities.Branch;
import com.orgpluse.entities.Department;
import com.orgpluse.entities.Designation;
import com.orgpluse.entities.Employee;
import com.orgpluse.exception.AccessDeniedException;
import com.orgpluse.jwt.JwtTokenGenerator;
import com.orgpluse.repositories.BranchRepository;
import com.orgpluse.repositories.DepartmentRepository;
import com.orgpluse.repositories.DesignationRepository;
import com.orgpluse.repositories.EmployeeRepository;
import com.orgpluse.response_wrapper.ResponseWrapper;
import com.orgpluse.response_wrapper.UniversalResponse;
import com.orgpluse.services.OrgpluseUserDetailsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Passwordless "Try the demo" sign-in.
 *
 * Find-or-creates one demo HR admin and one demo employee (plus a little
 * sample org structure) and issues a normal JWT for them. The demo accounts
 * get a random, never-disclosed password, so they cannot be used through the
 * regular login forms — only through the demo endpoints below.
 *
 * Disable entirely with  demo.enabled=false  (env: DEMO_ENABLED=false).
 */
@Service
public class DemoAuthService {

    static final String DEMO_ADMIN_EMAIL    = "demo.hr@orgplus.demo";
    static final String DEMO_EMPLOYEE_EMAIL = "demo.employee@orgplus.demo";
    static final String DEMO_EMPLOYEE_CODE  = "DEMO-001";

    @Value("${demo.enabled:true}")
    private boolean demoEnabled;

    @Autowired private AdminRepository adminRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private BranchRepository branchRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private DesignationRepository designationRepository;
    @Autowired private JwtTokenGenerator jwtTokenGenerator;
    @Autowired private OrgpluseUserDetailsService userDetailsService;
    @Autowired private UniversalResponse response;

    // ── HR panel ──────────────────────────────────────────────────────────────
    @Transactional
    public ResponseEntity<ResponseWrapper> demoAdmin() {
        requireEnabled();

        Admin admin = adminRepository.findByEmail(DEMO_ADMIN_EMAIL).orElseGet(() -> {
            Admin a = new Admin();
            a.setFullName("Demo HR");
            a.setEmail(DEMO_ADMIN_EMAIL);
            a.setPasswordHash(PasswordUtil.hash(UUID.randomUUID().toString()));
            a.setStatus("ACTIVE");
            return adminRepository.save(a);
        });
        admin.setStatus("ACTIVE");

        UserDetails ud = userDetailsService.loadUserByUsername(admin.getEmail());
        String token = jwtTokenGenerator.generateToken(ud, "ROLE_ADMIN");

        return response.send("Demo HR session started",
                new AdminLoginResponse(admin.getId(), admin.getFullName(), admin.getEmail(),
                        admin.getStatus(), "ROLE_ADMIN", token),
                HttpStatus.OK);
    }

    // ── Employee panel ────────────────────────────────────────────────────────
    @Transactional
    public ResponseEntity<ResponseWrapper> demoEmployee() {
        requireEnabled();

        Employee emp = employeeRepository.findByEmail(DEMO_EMPLOYEE_EMAIL).orElseGet(() -> {
            Branch branch = branchRepository.findAll().stream()
                    .filter(b -> "Demo HQ".equals(b.getName())).findFirst().orElseGet(() -> {
                        Branch b = new Branch();
                        b.setName("Demo HQ");
                        b.setCity("Bengaluru");
                        b.setCountry("India");
                        return branchRepository.save(b);
                    });
            Department dept = departmentRepository.findAll().stream()
                    .filter(d -> "Demo Engineering".equals(d.getName())).findFirst().orElseGet(() -> {
                        Department d = new Department();
                        d.setName("Demo Engineering");
                        d.setDescription("Sample department created for the live demo");
                        d.setIsActive(true);
                        return departmentRepository.save(d);
                    });
            Designation desig = designationRepository.findAll().stream()
                    .filter(d -> "Demo Software Engineer".equals(d.getTitle())).findFirst().orElseGet(() -> {
                        Designation d = new Designation();
                        d.setTitle("Demo Software Engineer");
                        d.setLevel(2);
                        return designationRepository.save(d);
                    });

            Employee e = new Employee();
            e.setEmployeeCode(DEMO_EMPLOYEE_CODE);
            e.setFirstName("Demo");
            e.setLastName("Employee");
            e.setEmail(DEMO_EMPLOYEE_EMAIL);
            e.setPasswordHash(PasswordUtil.hash(UUID.randomUUID().toString()));
            e.setPhone("9999999999");
            e.setGender("Other");
            e.setAddress("Demo Street, Bengaluru");
            e.setHireDate(LocalDate.now().minusMonths(6));
            e.setStatus("ACTIVE");
            e.setBranch(branch);
            e.setDepartment(dept);
            e.setDesignation(desig);
            return employeeRepository.save(e);
        });
        emp.setStatus("ACTIVE");

        UserDetails ud = userDetailsService.loadUserByUsername(emp.getEmail());
        String token = jwtTokenGenerator.generateToken(ud, "ROLE_EMPLOYEE");

        return response.send("Demo employee session started",
                new EmployeeLoginResponse(emp.getId(), emp.getEmployeeCode(), emp.getFirstName(),
                        emp.getLastName(), emp.getEmail(), emp.getPhone(), emp.getStatus(),
                        "ROLE_EMPLOYEE", token),
                HttpStatus.OK);
    }

    private void requireEnabled() {
        if (!demoEnabled) throw new AccessDeniedException("Demo mode is disabled on this server");
    }
}
