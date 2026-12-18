<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>운세 기록 | NEPALZZAYA</title>
    <jsp:include page="head.jsp" />
    <link rel="stylesheet" href="${CP}/resources/css/member.css">
</head>
<body class="inner-page">
<jsp:include page="header.jsp" />
<main class="inner-main">
    <section class="sheet sheet-wide">
        <a class="back-link" href="${CP}/ELCARO/myPage.do">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 12H4m7-7-7 7 7 7"/></svg>
            마이페이지
        </a>
        <h1>운세 기록</h1>
        <div class="stack">
            <c:choose>
                <c:when test="${empty sessionScope.user}">
                    <p class="member-copy">로그인하면 이전에 확인한 운세를 볼 수 있어요.</p>
                    <a class="btn btn-primary" href="${CP}/ELCARO/loginView.do">로그인</a>
                </c:when>
                <c:otherwise>
                    <c:choose>
                        <c:when test="${empty list}">
                            <p class="member-copy">아직 확인한 운세가 없어요.</p>
                        </c:when>
                        <c:otherwise>
                            <ul id="history-list">
                                <c:forEach var="vo" items="${list}">
                                    <li>
                                        <c:choose>
                                            <c:when test="${not empty vo.historyId}">
                                                <a class="history-row" href="${CP}/ELCARO/history.do?historyId=<c:out value='${vo.historyId}'/>">
                                                    <time><c:out value="${vo.result_date}" /></time>
                                                    <span>운세 보기
                                                        <svg class="arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="m9 5 7 7-7 7"/></svg>
                                                    </span>
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="history-row"><time><c:out value="${vo.result_date}" /></time>날짜만 저장됨</div>
                                            </c:otherwise>
                                        </c:choose>
                                    </li>
                                </c:forEach>
                            </ul>
                            <nav id="pagination" aria-label="운세 기록 페이지" hidden></nav>
                        </c:otherwise>
                    </c:choose>
                    <a class="btn btn-primary" href="${CP}/ELCARO/result.do">오늘의 운세 보기</a>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</main>
<script>
    (() => {
        const rows = document.querySelectorAll('#history-list > li');
        const pageSize = 11;
        if (rows.length <= pageSize) return;

        const pager = document.getElementById('pagination');
        function showPage(page) {
            const start = (page - 1) * pageSize;
            rows.forEach((row, index) => { row.hidden = index < start || index >= start + pageSize; });
            pager.querySelectorAll('button').forEach((button, index) => {
                button.setAttribute('aria-current', index === page - 1 ? 'page' : 'false');
            });
        }
        for (let page = 1; page <= Math.ceil(rows.length / pageSize); page++) {
            const button = document.createElement('button');
            button.type = 'button';
            button.textContent = page;
            button.setAttribute('aria-label', page + '페이지');
            button.addEventListener('click', () => {
                showPage(page);
                rows[(page - 1) * pageSize].scrollIntoView({ block: 'nearest' });
            });
            pager.append(button);
        }
        showPage(1);
        pager.hidden = false;
    })();
</script>
</body>
</html>
