<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<c:set var="startUrl" value="${empty sessionScope.user ? '/resources/Ne02_QuestionMemeber.html' : '/ELCARO/result.do'}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>오늘의 운세 | NEPALZZAYA</title>
    <jsp:include page="head.jsp" />
</head>
<body class="home-page">
<picture class="scene" aria-hidden="true">
    <source media="(max-width: 680px) and (orientation: portrait), (max-aspect-ratio: 10/11)" srcset="${CP}/resources/images/fortune-mobile.webp">
    <img src="${CP}/resources/images/fortune-night.webp" fetchpriority="high" alt="">
</picture>
<jsp:include page="header.jsp" />
<main class="hero">
    <h1>오늘은 어떤<br><span>하루일까요?</span></h1>
    <p>MBTI와 띠로 나만의 오늘 운세를 알아보세요.</p>
    <a class="btn btn-primary start" href="${CP}${startUrl}">오늘의 운세 보기 <svg class="arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M3 12h18m-8-8 8 8-8 8"/></svg></a>
</main>
</body>
</html>
