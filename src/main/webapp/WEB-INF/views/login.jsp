<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${not empty pageTitle ? pageTitle : 'Sign In — PERMATA Club Management System'}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body class="login-body">

<div class="login-shell">
    <!-- Left Institutional Branding Column -->
    <section class="login-brand-pane">
        <div>
            <span class="brand-badge">UMT · FSKM</span>
            <h1>PERMATA Club Management System</h1>
            <p>
                Information Technology Student Association (PERMATA)<br>
                Faculty of Computer Science &amp; Mathematics (FSKM),<br>
                <strong>Universiti Malaysia Terengganu (UMT)</strong>
            </p>

            <ul class="login-feature-list">
                <li><strong>UC-01:</strong> Scoped Role-Based Access Control (RBAC) &amp; Advisor Endorsement</li>
                <li><strong>UC-02:</strong> Program Proposals, Workspaces, Branching &amp; Club Advisor Reviews</li>
                <li><strong>UC-03:</strong> Live Program Discovery, Transactional Slot Tracking &amp; Registration</li>
                <li><strong>UC-04:</strong> Centralized Program Proposal &amp; Post-Mortem Archive</li>
                <li><strong>UC-05:</strong> Corporate &amp; Local Sponsorship Directory (CRM)</li>
            </ul>
        </div>

        <div class="login-no-signup-note">
            <strong>Institutional Roster Access Only (No Self-Signup):</strong><br>
            Member, Committee, and Club Advisor accounts are authenticated directly against
            <code>permata_db.users</code> in MySQL.
        </div>
    </section>

    <!-- Right Sign-In Form Column (Login Only — No Registration Form or Link) -->
    <section class="login-form-pane">
        <h2>Sign In to PERMATA Portal</h2>
        <p class="muted-text" style="margin-top:0; margin-bottom:14px;">
            Authenticate with your Matric / Staff ID or official email from <code>permata_db</code>.
        </p>

        <c:if test="${param.loggedOut == '1'}">
            <div class="banner banner-info">
                <span>Session ended cleanly. You have been signed out.</span>
            </div>
        </c:if>

        <c:if test="${param.authRequired == '1'}">
            <div class="banner banner-warning">
                <span>Authentication required: Please sign in to access protected PERMATA modules.</span>
            </div>
        </c:if>

        <c:if test="${not empty dbWarning}">
            <div class="banner banner-warning">
                <span><c:out value="${dbWarning}"/></span>
            </div>
        </c:if>

        <c:if test="${not empty loginError}">
            <div class="banner banner-error">
                <span><c:out value="${loginError}"/></span>
            </div>
        </c:if>

        <!-- Quick-Fill Seeded Accounts from permata_db -->
        <div class="muted-text" style="font-weight:700; text-transform:uppercase; letter-spacing:0.04em;">
            Quick-Fill Seeded Account (Password: permata123):
        </div>
        <div class="preset-grid">
            <c:choose>
                <c:when test="${not empty presetUsers}">
                    <c:forEach var="demoUser" items="${presetUsers}">
                        <button type="button" class="preset-btn"
                                onclick="fillAccount('${demoUser.email}', this)">
                            <strong><c:out value="${demoUser.roleLabel}"/></strong>
                            <span><c:out value="${demoUser.fullName}"/> (<c:out value="${demoUser.userId}"/>)</span>
                        </button>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <button type="button" class="preset-btn" onclick="fillAccount('admin.permata@ocean.umt.edu.my', this)">
                        <strong>High Committee</strong>
                        <span>S68412 · admin.permata@ocean.umt.edu.my</span>
                    </button>
                    <button type="button" class="preset-btn" onclick="fillAccount('exco.permata@ocean.umt.edu.my', this)">
                        <strong>Executive Committee (Exco)</strong>
                        <span>S68904 · exco.permata@ocean.umt.edu.my</span>
                    </button>
                    <button type="button" class="preset-btn" onclick="fillAccount('member.permata@ocean.umt.edu.my', this)">
                        <strong>General Member</strong>
                        <span>S71230 · member.permata@ocean.umt.edu.my</span>
                    </button>
                    <button type="button" class="preset-btn" onclick="fillAccount('advisor.permata@umt.edu.my', this)">
                        <strong>Club Advisor</strong>
                        <span>ADV-04 · advisor.permata@umt.edu.my</span>
                    </button>
                </c:otherwise>
            </c:choose>
        </div>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="form-group">
                <label for="identifierInput">Email or Matric / Staff ID</label>
                <input type="text" id="identifierInput" name="identifier" class="form-control"
                       value="<c:out value='${not empty enteredIdentifier ? enteredIdentifier : "admin.permata@ocean.umt.edu.my"}'/>"
                       placeholder="e.g., S68412, ADV-04, or admin.permata@ocean.umt.edu.my" required>
            </div>

            <div class="form-group">
                <label for="passwordInput">Password</label>
                <input type="password" id="passwordInput" name="password" class="form-control"
                       value="permata123" required>
            </div>

            <button type="submit" class="btn btn-primary" style="width:100%; padding:10px 16px; margin-top:6px;">
                Sign In
            </button>
        </form>
    </section>
</div>

<script>
    function fillAccount(email, btnElem) {
        var idInput = document.getElementById('identifierInput');
        var pwInput = document.getElementById('passwordInput');
        if (idInput) idInput.value = email;
        if (pwInput) pwInput.value = 'permata123';

        var buttons = document.querySelectorAll('.preset-btn');
        for (var i = 0; i < buttons.length; i++) {
            buttons[i].classList.remove('selected');
        }
        if (btnElem) btnElem.classList.add('selected');
    }
</script>
</body>
</html>
