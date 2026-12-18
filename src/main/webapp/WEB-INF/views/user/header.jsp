<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<header class="site-header">
    <a class="brand" href="${CP}/user/mainPage.do" aria-label="NEPALZZAYA 홈">NEPALZZAYA</a>
    <nav aria-label="회원 메뉴">
        <c:choose>
            <c:when test="${not empty sessionScope.user}">
                <span class="user-name"><c:out value="${sessionScope.niName}"/>님</span>
                <a href="${CP}/ELCARO/myPage.do">마이페이지</a>
                <a class="nav-outline" href="${CP}/ELCARO/logout.do" onclick="return confirm('로그아웃할까요?')">로그아웃</a>
            </c:when>
            <c:otherwise>
                <a href="${CP}/ELCARO/loginView.do">로그인</a>
                <a class="nav-outline" href="${CP}/ELCARO/SignUp.do">회원가입</a>
            </c:otherwise>
        </c:choose>
    </nav>
</header>
