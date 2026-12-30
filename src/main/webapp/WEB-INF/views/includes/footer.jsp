<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        </main>

        <footer class="app-footer">
            <div>
                <strong>PERMATA Club Management System</strong> · Faculty of Computer Science &amp; Mathematics (FSKM), Universiti Malaysia Terengganu (UMT)
            </div>
            <div>
                Strict JSP/Servlet/DAO MVC Architecture · MySQL Database (permata_db)
            </div>
        </footer>
    </div>
</div>

<script>
    function triggerExternalMock(portalName) {
        var box = document.getElementById('externalMockToast');
        var txt = document.getElementById('externalMockToastText');
        if (box && txt) {
            txt.textContent = 'External Link Notice: Non-blocking shortcut to ' + portalName + '.';
            box.classList.add('visible');
            window.scrollTo({ top: 0, behavior: 'smooth' });
        }
        return false;
    }

    function dismissExternalMock() {
        var box = document.getElementById('externalMockToast');
        if (box) {
            box.classList.remove('visible');
        }
    }

    function togglePriorEditionSelect(selectElem) {
        var wrap = document.getElementById('priorEditionGroupWrap');
        if (wrap && selectElem) {
            wrap.style.display = (selectElem.value === 'yes') ? 'block' : 'none';
        }
    }
</script>
</body>
</html>
