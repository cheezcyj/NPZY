<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<c:set var="guest" value="${true}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>비회원 운세 보기 | NEPALZZAYA</title>
    <jsp:include page="head.jsp" />
</head>
<body class="inner-page">
<jsp:include page="header.jsp" />
<main class="inner-main">
    <section class="sheet">
        <a class="back-link" href="${CP}/resources/Ne02_QuestionMemeber.html"><svg class="arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M21 12H3m8-8-8 8 8 8"/></svg> 돌아가기</a>
        <h1>오늘의 운세</h1>
        <form class="stack" action="${CP}/ELCARO/getNick.do" method="get">
            <div class="field">
                <label for="nickname">닉네임</label>
                <input id="nickname" type="text" required maxlength="30" placeholder="닉네임을 입력하세요" autocomplete="nickname">
            </div>
            <%@ include file="fortune-fields.jspf" %>
            <button type="submit" class="btn btn-primary">운세 보기 <svg class="arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M3 12h18m-8-8 8 8-8 8"/></svg></button>
        </form>
    </section>
</main>
<script>
    const nickname = document.getElementById('nickname');
    nickname.addEventListener('input', () => {
        nickname.setCustomValidity(nickname.value.trim() ? '' : '닉네임을 입력해 주세요.');
    });
    nickname.form.addEventListener('submit', () => {
        // Keep the nickname out of the result URL and scope it to this tab.
        try {
            sessionStorage.setItem('fortune-nickname', nickname.value.trim());
        } catch {
            // The result can still be viewed when browser storage is blocked.
        }
    });
</script>
</body>
</html>
