<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
        </main>

        <footer class="app-footer">
            <div>
                <strong>PERMATA Club Management System</strong> · Universiti Malaysia Terengganu (UMT) · PITA Final Year Project
            </div>
            <div>
                30% Clickable Prototype · Strict JSP/Servlet MVC Architecture (In-Memory Mock Store)
            </div>
        </footer>
    </div>
</div>

<script>
    function triggerExternalMock(portalName) {
        var box = document.getElementById('externalMockToast');
        var txt = document.getElementById('externalMockToastText');
        if (box && txt) {
            txt.textContent = '30% Prototype Placeholder: Non-blocking external shortcut to ' + portalName + ' (no outbound redirect in prototype mode).';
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
