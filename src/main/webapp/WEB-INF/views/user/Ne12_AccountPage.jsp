<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>계정 관리 | NEPALZZAYA</title>
    <jsp:include page="head.jsp" />
    <link rel="stylesheet" href="${CP}/resources/css/member.css">
</head>
<body class="inner-page">
<jsp:include page="header.jsp" />
<main class="inner-main">
    <section class="sheet">
        <a class="back-link" href="${CP}/ELCARO/myPage.do">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 12H4m7-7-7 7 7 7"/></svg>
            마이페이지
        </a>
        <h1>계정 관리</h1>
        <div class="stack">
            <c:choose>
                <c:when test="${empty sessionScope.user}">
                    <p class="member-copy">계정을 관리하려면 로그인해 주세요.</p>
                    <a class="btn btn-primary" href="${CP}/ELCARO/loginView.do">로그인</a>
                </c:when>
                <c:otherwise>
                    <p class="member-copy">탈퇴하면 회원 정보와 이전 운세 기록이 모두 삭제돼요. 삭제한 정보는 복구할 수 없어요.</p>
                    <button class="btn btn-danger" id="delete-account" type="button">회원 탈퇴</button>
                    <p class="form-error" role="alert" id="delete-error" hidden></p>
                    <a class="btn btn-subtle" id="login-link" href="${CP}/ELCARO/loginView.do" hidden>로그인</a>
                    <script>
                        (() => {
                            const button = document.getElementById('delete-account');
                            const error = document.getElementById('delete-error');
                            const login = document.getElementById('login-link');
                            button.addEventListener('click', async () => {
                                if (button.disabled || !window.confirm('회원 정보와 운세 기록을 삭제하고 탈퇴할까요?\n이 작업은 되돌릴 수 없어요.')) return;
                                button.disabled = true;
                                button.textContent = '탈퇴 처리 중';
                                error.hidden = true;
                                try {
                                    const response = await fetch('${CP}/ELCARO/deleteAccount.do', {
                                        method: 'POST',
                                        signal: AbortSignal.timeout(15000)
                                    });
                                    if (!response.ok) throw new Error();
                                    const data = await response.json();
                                    if (data.msgId === '30') {
                                        window.alert('회원 탈퇴가 완료됐어요.');
                                        window.location.replace(login.href);
                                        return;
                                    }
                                    if (data.msgId === '10') {
                                        error.textContent = '다시 로그인해 주세요.';
                                        button.hidden = true;
                                        login.hidden = false;
                                    } else {
                                        error.textContent = '탈퇴하지 못했어요. 잠시 후 다시 시도해 주세요.';
                                        button.textContent = '회원 탈퇴';
                                        button.disabled = false;
                                    }
                                } catch {
                                    error.textContent = '탈퇴 여부를 확인하지 못했어요. 로그인 화면에서 계정 상태를 확인해 주세요.';
                                    button.hidden = true;
                                    login.hidden = false;
                                }
                                error.hidden = false;
                            });
                        })();
                    </script>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</main>
</body>
</html>
