<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body class="login-body">

<div class="login-shell">
    <!-- Left Institutional Branding Column -->
    <section class="login-brand-pane">
        <div>
            <span class="brand-badge">30% Clickable MVC Prototype · PITA FYP</span>
            <h1>PERMATA Club Management System</h1>
            <p>
                Persatuan Mahasiswa Teknologi Maklumat (PERMATA)<br>
                Faculty of Computer Science &amp; Mathematics (FSKM),<br>
                <strong>Universiti Malaysia Terengganu (UMT)</strong>
            </p>

            <ul class="login-feature-list">
                <li><strong>UC-01:</strong> Scoped Role-Based Access Control (RBAC) &amp; Advisor Endorsement</li>
                <li><strong>UC-02:</strong> Program Proposals, Workspaces &amp; Annual Edition Branching</li>
                <li><strong>UC-03:</strong> Member Program Discovery, Slot Tracking &amp; Registration</li>
                <li><strong>UC-04:</strong> Centralized Kertas Kerja &amp; Post-Mortem Repository</li>
                <li><strong>UC-05:</strong> Corporate &amp; Local Sponsorship Directory (CRM)</li>
            </ul>
        </div>

        <div class="login-no-signup-note">
            <strong>Institutional Roster Access Only (No Self-Signup):</strong><br>
            Student and Advisor accounts are provisioned via official UMT PERMATA membership records.
            Select any preset demo persona on the right to evaluate the 30% prototype.
        </div>
    </section>

    <!-- Right Sign-In Form Column (Login Only — No Registration Form or Link) -->
    <section class="login-form-pane">
        <h2>Sign In to PERMATA Portal</h2>
        <p class="muted-text" style="margin-top:0; margin-bottom:14px;">
            Choose a preset demo persona or enter a mock UMT Matric / Staff ID.
        </p>

        <c:if test="${param.loggedOut == '1'}">
            <div class="banner banner-info">
                <span>Session ended cleanly. You have been signed out of the prototype.</span>
            </div>
        </c:if>

        <c:if test="${param.authRequired == '1'}">
            <div class="banner banner-warning">
                <span>Authentication required: Please sign in to access protected PERMATA modules.</span>
            </div>
        </c:if>

        <c:if test="${not empty loginError}">
            <div class="banner banner-error">
                <span><c:out value="${loginError}"/></span>
            </div>
        </c:if>

        <!-- Quick-Fill Preset Cards for Live 30% Presentation Walkthrough -->
        <div class="muted-text" style="font-weight:700; text-transform:uppercase; letter-spacing:0.04em;">
            Quick-Fill Preset Demo Persona:
        </div>
        <div class="preset-grid">
            <c:forEach var="demoUser" items="${presetUsers}">
                <button type="button" class="preset-btn"
                        onclick="selectDemoPersona('${demoUser.roleCode}', '${demoUser.email}', this)">
                    <strong><c:out value="${demoUser.roleLabel}"/></strong>
                    <span><c:out value="${demoUser.fullName}"/> (<c:out value="${demoUser.userId}"/>)</span>
                </button>
            </c:forEach>
        </div>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="form-group">
                <label for="presetRoleSelect">Preset Demo Account Selector</label>
                <select id="presetRoleSelect" name="presetRole" class="form-control" onchange="syncFromDropdown(this)">
                    <option value="ADMIN" data-email="admin.permata@ocean.umt.edu.my">
                        High Committee (Admin) — Nurul Aina Sofea (S68412)
                    </option>
                    <option value="EXCO" data-email="exco.permata@ocean.umt.edu.my">
                        Executive Committee (Exco) — Muhammad Haziq Danial (S68904)
                    </option>
                    <option value="MEMBER" data-email="member.permata@ocean.umt.edu.my">
                        General Member — Farah Nabila (S71230)
                    </option>
                    <option value="ADVISOR" data-email="advisor.permata@umt.edu.my">
                        UMT Club Advisor — Dr. Ahmad Faizal (UMT-ADV-04)
                    </option>
                    <option value="CUSTOM">
                        Manual Matric ID / UMT Email Entry
                    </option>
                </select>
            </div>

            <div class="form-group">
                <label for="identifierInput">UMT Email or Matric / Staff ID</label>
                <input type="text" id="identifierInput" name="identifier" class="form-control"
                       value="<c:out value='${not empty enteredIdentifier ? enteredIdentifier : "admin.permata@ocean.umt.edu.my"}'/>"
                       placeholder="e.g., S68412 or admin.permata@ocean.umt.edu.my" required>
            </div>

            <div class="form-group">
                <label for="passwordInput">Password (Prototype Demo)</label>
                <input type="password" id="passwordInput" name="password" class="form-control"
                       value="permata123" required>
            </div>

            <button type="submit" class="btn btn-primary" style="width:100%; padding:10px 16px; margin-top:6px;">
                Sign In to 30% Prototype (/login)
            </button>
        </form>
    </section>
</div>

<script>
    function selectDemoPersona(roleCode, email, btnElem) {
        var sel = document.getElementById('presetRoleSelect');
        var idInput = document.getElementById('identifierInput');
        var pwInput = document.getElementById('passwordInput');
        if (sel) sel.value = roleCode;
        if (idInput) idInput.value = email;
        if (pwInput) pwInput.value = 'permata123';

        var buttons = document.querySelectorAll('.preset-btn');
        for (var i = 0; i < buttons.length; i++) {
            buttons[i].classList.remove('selected');
        }
        if (btnElem) btnElem.classList.add('selected');
    }

    function syncFromDropdown(sel) {
        var opt = sel.options[sel.selectedIndex];
        var email = opt ? opt.getAttribute('data-email') : null;
        var idInput = document.getElementById('identifierInput');
        if (email && idInput) {
            idInput.value = email;
        } else if (idInput && sel.value === 'CUSTOM') {
            idInput.value = '';
            idInput.focus();
        }
    }
</script>
</body>
</html>
