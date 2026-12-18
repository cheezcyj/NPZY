<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>회원가입 | NEPALZZAYA</title>
    <jsp:include page="head.jsp" />
    <script defer src="${CP}/resources/js/auth.js"></script>
</head>
<body class="inner-page">
<jsp:include page="header.jsp" />
<main class="inner-main">
    <section class="sheet sheet-wide">
        <a class="back-link" href="${CP}/ELCARO/loginView.do">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 12H4m7-7-7 7 7 7"/></svg>
            로그인으로
        </a>
        <h1>회원가입</h1>
        <form class="stack" method="post" action="${CP}/ELCARO/save.do"
              data-next="${CP}/ELCARO/loginView.do" data-check="${CP}/ELCARO/idCheck.do">
            <div class="field">
                <label for="userId">아이디</label>
                <div class="input-action">
                    <input id="userId" name="id" type="text" maxlength="15" autocomplete="username"
                           autocapitalize="none" spellcheck="false" aria-describedby="id-status" required>
                    <button id="check-id" type="button" class="btn btn-subtle">중복 확인</button>
                </div>
                <small id="id-status" role="status" hidden></small>
            </div>
            <div class="field">
                <label for="userNick">닉네임</label>
                <input id="userNick" name="nickname" type="text" maxlength="15" autocomplete="nickname" required>
            </div>
            <div class="field-row">
                <div class="field">
                    <label for="userPassword">비밀번호</label>
                    <input id="userPassword" name="password" type="password" minlength="4" maxlength="20"
                           autocomplete="new-password" placeholder="4~20자" required>
                </div>
                <div class="field">
                    <label for="checkPassword">비밀번호 확인</label>
                    <input id="checkPassword" type="password" maxlength="20" autocomplete="new-password" required>
                </div>
            </div>
            <%@ include file="fortune-fields.jspf" %>
            <p class="form-error" role="alert" hidden></p>
            <button id="signUpInfo" type="submit" class="btn btn-primary">회원가입</button>
        </form>
    </section>
</main>
</body>
</html>
