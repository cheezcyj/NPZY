<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>관리자 로그인 | NEPALZZAYA</title>
    <jsp:include page="../user/head.jsp" />
    <link rel="stylesheet" href="${CP}/resources/css/admin-login.css">
</head>
<body class="inner-page">
    <header class="site-header">
        <a class="brand" href="${CP}/user/mainPage.do" aria-label="NEPALZZAYA 홈">NEPALZZAYA</a>
    </header>
    <main class="inner-main">
        <section class="sheet">
            <h1>관리자 로그인</h1>
            <form class="stack" method="post" action="${CP}/admin/login.do">
                <input type="hidden" name="adminCsrf" value="${adminCsrf}">
                <div class="field">
                    <label for="adminId">관리자 아이디</label>
                    <input id="adminId" name="adminId" value="<c:out value='${enteredId}'/>" maxlength="32" required autocomplete="username" spellcheck="false" autocapitalize="off">
                </div>
                <div class="field">
                    <label for="password">비밀번호</label>
                    <input type="password" id="password" name="password" required maxlength="128" autocomplete="current-password">
                </div>
                <c:if test="${not empty error}"><p role="alert" class="form-error"><c:out value="${error}"/></p></c:if>
                <c:if test="${not empty notice}"><p role="status"><c:out value="${notice}"/></p></c:if>
                <button class="btn btn-primary" type="submit">로그인 <svg viewBox="0 0 24 24" class="arrow" aria-hidden="true"><path d="M3 12h18m-7-7 7 7-7 7"/></svg></button>
            </form>
            <p class="form-note"><a href="${CP}/user/mainPage.do">사이트로 돌아가기</a></p>
        </section>
    </main>
</body>
</html>
