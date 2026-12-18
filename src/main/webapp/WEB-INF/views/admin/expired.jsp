<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>다시 로그인 | NEPALZZAYA</title>
    <jsp:include page="../user/head.jsp" />
</head>
<body class="inner-page">
<main class="inner-main">
    <section class="sheet stack">
        <h1>요청을 확인할 수 없어요</h1>
        <p>변경 사항을 저장하지 않았어요. 관리자 화면에서 다시 시작해 주세요.</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/login.do">관리자 화면으로</a>
    </section>
</main>
</body>
</html>
