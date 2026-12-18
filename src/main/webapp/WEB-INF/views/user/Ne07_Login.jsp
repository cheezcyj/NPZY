<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>로그인 | NEPALZZAYA</title>
    <jsp:include page="head.jsp" />
    <script defer src="${CP}/resources/js/auth.js"></script>
</head>
<body class="inner-page">
<jsp:include page="header.jsp" />
<main class="inner-main">
    <section class="sheet">
        <a class="back-link" href="${CP}/user/mainPage.do">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 12H4m7-7-7 7 7 7"/></svg>
            홈으로
        </a>
        <h1>로그인</h1>
        <form class="stack" method="post" action="${CP}/ELCARO/doLogin.do" data-next="${CP}/user/mainPage.do">
            <div class="field">
                <label for="userId">아이디</label>
                <input id="userId" name="userId" type="text" maxlength="20" autocomplete="username"
                       autocapitalize="none" spellcheck="false" required>
            </div>
            <div class="field">
                <label for="passwd">비밀번호</label>
                <input id="passwd" name="passwd" type="password" maxlength="100" autocomplete="current-password" required>
            </div>
            <p class="form-error" role="alert" hidden></p>
            <button id="doLogin" type="submit" class="btn btn-primary">로그인</button>
        </form>
        <p class="form-note">아직 회원이 아니신가요? <a href="${CP}/ELCARO/SignUp.do">회원가입</a></p>
    </section>
</main>
</body>
</html>
