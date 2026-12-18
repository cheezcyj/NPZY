<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="CP" value="${pageContext.request.contextPath}" />
<c:set var="hasLink" value="${activeShare or not empty shareToken}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <title>운세 공유 | NEPALZZAYA</title>
    <meta name="referrer" content="no-referrer">
    <meta name="robots" content="noindex, nofollow, noarchive">
    <jsp:include page="head.jsp" />
    <link rel="stylesheet" href="${CP}/resources/css/member.css">
    <script defer src="${CP}/resources/js/fortune-share.js"></script>
</head>
<body class="inner-page">
<jsp:include page="header.jsp" />
<main class="inner-main">
    <section class="sheet">
        <a class="back-link" href="${CP}/ELCARO/myPage.do">
            <svg class="arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="M20 12H4m7-7-7 7 7 7"/></svg>
            마이페이지
        </a>
        <h1>운세 공유</h1>
        <div class="stack">
            <c:choose>
                <c:when test="${empty sessionScope.user}">
                    <p class="member-copy">로그인하면 운세 링크를 공유할 수 있어요.</p>
                    <a class="btn btn-primary" href="${CP}/ELCARO/loginView.do">로그인</a>
                </c:when>
                <c:when test="${unavailable or empty historyId or empty csrfToken}">
                    <p class="member-copy">공유할 운세를 불러오지 못했어요. 운세 기록에서 다시 선택해 주세요.</p>
                    <a class="btn btn-primary" href="${CP}/ELCARO/resultSelect.do">운세 기록 보기</a>
                </c:when>
                <c:otherwise>
                    <a class="history-row" href="${CP}/ELCARO/history.do?historyId=<c:out value='${historyId}'/>">
                        <time><c:out value="${fortuneDate}"/></time>
                        <span>운세 보기 <svg class="arrow" viewBox="0 0 24 24" aria-hidden="true"><path d="m9 5 7 7-7 7"/></svg></span>
                    </a>
                    <c:choose>
                        <c:when test="${hasLink}">
                            <p class="member-copy">
                                이 링크는 <strong><c:out value="${expiresAt}"/></strong>까지 유효해요.
                                <c:choose>
                                    <c:when test="${empty shareToken}">기존 링크를 다시 표시할 수 없어요. 공유를 중단한 뒤 새 링크를 만들 수 있어요.</c:when>
                                    <c:otherwise>링크를 받은 사람은 로그인 없이 이 날짜의 운세를 볼 수 있어요.</c:otherwise>
                                </c:choose>
                            </p>
                        </c:when>
                        <c:otherwise>
                            <p class="member-copy">링크를 받은 사람은 <strong>7일 동안</strong> 로그인 없이 운세 날짜와 다섯 가지 결과를 볼 수 있어요. 닉네임, MBTI, 띠는 공개되지 않아요.</p>
                        </c:otherwise>
                    </c:choose>
                    <p class="local-share-note" id="local-share" hidden>이 기기에서만 열 수 있는 링크예요.</p>
                    <c:if test="${not empty shareToken}">
                        <div class="share-links" hidden>
                            <button type="button" data-network="facebook">
                                <img src="${CP}/resources/images/share/facebook.png" width="48" height="48" alt="">페이스북
                            </button>
                            <button type="button" data-network="naver">
                                <img src="${CP}/resources/images/share/naver.png" width="48" height="48" alt="">네이버
                            </button>
                            <button type="button" data-network="twitter">
                                <img src="${CP}/resources/images/share/twitter.png" width="48" height="48" alt="">트위터
                            </button>
                        </div>
                        <button class="btn btn-primary" type="button" id="copy-link" hidden
                                data-path="${CP}/ELCARO/shared.do" data-token="<c:out value='${shareToken}'/>">
                            <img src="${CP}/resources/images/share/link.png" width="20" height="20" alt="">
                            링크 복사
                        </button>
                        <input aria-label="운세 공유 링크" id="share-url" readonly hidden>
                        <p class="member-copy" role="status" id="share-status" hidden></p>
                        <noscript>링크를 복사하거나 공유하려면 브라우저에서 자바스크립트를 켜 주세요.</noscript>
                    </c:if>
                    <form id="share-form" method="post" action="${CP}/ELCARO/${hasLink ? 'revokeShare' : 'createShare'}.do">
                        <input type="hidden" name="historyId" value="<c:out value='${historyId}'/>">
                        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                        <c:choose>
                            <c:when test="${hasLink}">
                                <button type="submit" class="btn btn-subtle" id="revoke-share">공유 중단</button>
                            </c:when>
                            <c:otherwise>
                                <button type="submit" class="btn btn-primary">공유 링크 만들기</button>
                            </c:otherwise>
                        </c:choose>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </section>
</main>
</body>
</html>
