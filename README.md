# PERMATA Club Management System — 30% Clickable Prototype (`PITA FYP`)

**Institution:** Faculty of Computer Science & Mathematics (FSKM), Universiti Malaysia Terengganu (UMT)  
**Architecture:** Strict Model–View–Controller (MVC) using Java Servlets, JavaBeans + In-Memory Mock Store, and pure JSTL/EL JSP Views (`<scripting-invalid>true</scripting-invalid>`).  
**Target Server:** Apache Tomcat 9.x (`javax.servlet` 4.0 / JSTL 1.2) · JDK 11 / 17 / 21 · Apache Maven WAR.

---

## 1. Strict MVC Folder Structure & Separation of Concerns

```text
Prototype_30_v1/
├── pom.xml                                        # Standard Maven WAR configuration (Tomcat 9 / Servlet 4.0 + JSTL 1.2)
├── README.md                                      # Examiner MVC architecture & request-flow verification guide
└── src/main/
    ├── java/com/permata/
    │   ├── model/                                 # MODEL LAYER — Plain JavaBeans/DTOs & In-Memory Mock Store
    │   │   ├── User.java                          # Member, Exco, High Committee & UMT Club Advisor entity
    │   │   ├── RoleScope.java                     # Club-wide & Bureau/Program-scoped RBAC record
    │   │   ├── Program.java                       # Event proposal, capacity/slot counter & Advisor review state
    │   │   ├── ProgramGroup.java                  # Program workspace, past-edition branch link, scoped roles & tasks
    │   │   ├── Registration.java                  # Member program registration record
    │   │   ├── DocumentRecord.java                # Kertas Kerja proposal, post-mortem & minutes archive record
    │   │   ├── Sponsor.java                       # Corporate & local sponsor CRM record
    │   │   └── DemoStore.java                     # Thread-safe singleton mock repository (no SQL required)
    │   │
    │   └── controller/                            # CONTROLLER LAYER — HttpServlets & Route Guard Filter
    │       ├── AuthFilter.java                    # Guards /dashboard and /uc/*; unpacks PRG flash status banners
    │       ├── AuthServlet.java                   # Handles /login, /logout, and /switch-role (HttpSession)
    │       ├── DashboardServlet.java              # Handles /dashboard summary metrics & mock-data reset
    │       ├── RbacServlet.java                   # Handles /uc/rbac (UC-01)
    │       ├── ProgramServlet.java                # Handles /uc/programs (UC-02)
    │       ├── RegistrationServlet.java           # Handles /uc/register (UC-03)
    │       ├── DocumentServlet.java               # Handles /uc/docs (UC-04)
    │       └── SponsorServlet.java                # Handles /uc/sponsors (UC-05)
    │
    └── webapp/                                    # VIEW LAYER — Pure JSTL/EL JSP Views & Static Stylesheet
        ├── index.jsp                              # Declarative redirect to /dashboard
        ├── assets/css/app.css                     # Self-contained offline institutional UI stylesheet
        ├── META-INF/context.xml                   # Default context path (/permata-prototype)
        └── WEB-INF/
            ├── web.xml                            # Servlet/Filter mappings + <scripting-invalid>true</scripting-invalid>
            └── views/                             # Protected JSP views (unreachable directly; served only via Servlets)
                ├── login.jsp                      # Institutional login + 4 preset demo personas (NO self-signup)
                ├── dashboard.jsp                  # Summary cards, prototype banner & Use Case matrix
                ├── rbac.jsp                       # UC-01 view
                ├── programs.jsp                   # UC-02 view
                ├── register.jsp                   # UC-03 view
                ├── docs.jsp                       # UC-04 view
                ├── sponsors.jsp                   # UC-05 view
                └── includes/
                    ├── header.jsp                 # Topbar, active user badge, "Switch Demo Role" & PRG banner
                    ├── sidebar.jsp                # Persistent side navigation (Dashboard, UC-01..UC-05, Mock Ext, Logout)
                    └── footer.jsp                 # Shared footer & lightweight UI helpers
```

### Examiner Verification of Strict MVC Separation
1. **Protected Views (`/WEB-INF/views/*.jsp`):** Direct browser requests to `.jsp` view files are blocked by the Servlet container; every page must be requested through its mapped `HttpServlet` controller.
2. **Zero Java Scriptlets in JSPs:** `WEB-INF/web.xml` enforces `<scripting-invalid>true</scripting-invalid>`. Views use **only** JSTL (`<c:forEach>`, `<c:choose>`, `<c:if>`, `<c:out>`) and EL (`${...}`). No SQL, no business rules, and no `DemoStore` mutations exist inside JSPs.
3. **Post-Redirect-Get (PRG) Request Flow:**
   - **Browser `GET /uc/...`** $\rightarrow$ `AuthFilter` verifies `HttpSession` (`currentUser`) $\rightarrow$ `Controller.doGet()` reads immutable/snapshot attributes from `DemoStore` $\rightarrow$ `RequestDispatcher.forward()` renders `/WEB-INF/views/*.jsp`.
   - **Browser `POST /uc/...`** $\rightarrow$ `AuthFilter` verifies `HttpSession` $\rightarrow$ `Controller.doPost()` checks RBAC role permissions, executes dummy mutation on `DemoStore`, stores status flash message in `HttpSession`, and sends `302 Redirect` (`PRG`) back to `GET /uc/...`.

---

## 2. Preset Demo Personas (Login Only — No Self-Signup)

| Preset Role | Name | ID / UMT Email | Password | Primary Use Cases |
| :--- | :--- | :--- | :--- | :--- |
| **High Committee (Admin)** | Nurul Aina Sofea | `S68412` / `admin.permata@ocean.umt.edu.my` | `permata123` | **UC-01** (RBAC) + inherits Exco (**UC-02, UC-04, UC-05**) |
| **Executive Committee (Exco)** | Muhammad Haziq Danial | `S68904` / `exco.permata@ocean.umt.edu.my` | `permata123` | **UC-02** (Programs), **UC-04** (Docs), **UC-05** (Sponsors CRM) |
| **General Member** | Farah Nabila | `S71230` / `member.permata@ocean.umt.edu.my` | `permata123` | **UC-03** (View & Register / Cancel Program Slot) |
| **UMT Club Advisor** | Dr. Ahmad Faizal | `UMT-ADV-04` / `advisor.permata@umt.edu.my` | `permata123` | **UC-02** & **UC-04** Proposal Review + **UC-01** RBAC Endorsement |

> **Tip for 30% Presentation:** Use the **"Switch Demo Role"** selector in the persistent top bar on any screen to switch personas instantaneously without returning to `/login`, or click **"Reset All Mock Data"** on `/dashboard` to restore initial demo records.

---

## 3. Building & Deploying on Apache Tomcat 9 (or NetBeans IDE)

### Option A: Open Directly in Apache NetBeans
1. Click **File $\rightarrow$ Open Project** and select `Prototype_30_v1`.
2. Right-click the project $\rightarrow$ **Properties $\rightarrow$ Run** and select **Apache Tomcat 9.0**.
3. Click **Run Project (F6)** — opens `http://localhost:8080/permata-prototype/login`.

### Option B: Build WAR via Maven CLI & Deploy to Tomcat
```powershell
mvn clean package
```
Copy `target/permata-prototype.war` into `<TOMCAT_HOME>/webapps/`, start Tomcat (`startup.bat`), and browse to:
- `http://localhost:8080/permata-prototype/login`
