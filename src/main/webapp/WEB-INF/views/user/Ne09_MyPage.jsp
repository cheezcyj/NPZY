<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>마이페이지 | NEPALZZAYA</title>
    <jsp:include page="head.jsp" />
</head>
<body class="home-page">
<picture class="scene" aria-hidden="true">
    <source media="(max-width: 680px) and (orientation: portrait), (max-aspect-ratio: 10/11)" srcset="${CP}/resources/images/fortune-mobile.webp">
    <img src="${CP}/resources/images/fortune-night.webp" fetchpriority="high" alt="">
</picture>
<jsp:include page="header.jsp" />
<main class="hero choice">
    <c:choose>
        <c:when test="${not empty sessionScope.user}">
            <h1><span class="welcome-name"><c:out value="${sessionScope.niName}"/>님</span>마이페이지</h1>
            <a class="btn btn-primary start" href="${CP}/ELCARO/resultSelect.do">이전 운세 확인 <svg class="arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M3 12h18m-8-8 8 8-8 8"/></svg></a>
            <a class="btn btn-subtle start" href="${CP}/ELCARO/result.do">오늘의 운세 보기</a>
            <a class="test-link" href="${CP}/ELCARO/accountPage.do">계정 관리</a>
        </c:when>
        <c:otherwise>
            <h1>마이페이지</h1>
            <p>로그인하면 운세 기록을 볼 수 있어요.</p>
            <a class="btn btn-primary start" href="${CP}/ELCARO/loginView.do">로그인 <svg class="arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M3 12h18m-8-8 8 8-8 8"/></svg></a>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
