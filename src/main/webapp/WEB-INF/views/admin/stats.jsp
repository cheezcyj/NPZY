<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="title" value="통계 분석"/>
<c:set var="active" value="stats"/>
<%@ include file="shell-start.jspf" %>
<div class="report">
    <%@ include file="trend.jspf" %>
    <section class="panel" id="days">
        <div class="panel-head"><h2>일별 가입과 운세 조회</h2><span class="muted">최근 ${days}일</span></div>
        <p class="muted caption">한국 시간 기준으로 오늘의 운세를 불러온 횟수를 집계해요. 같은 날 다시 본 횟수도 포함해요.</p>
        <div class="table-wrap">
            <table class="numbers">
                <thead><tr><th scope="col">날짜</th><th scope="col">가입</th><th scope="col">회원 조회</th><th scope="col">비회원 조회</th><th scope="col">총 조회</th></tr></thead>
                <tbody>
                    <c:forEach var="n" begin="1" end="${days}">
                        <c:set var="point" value="${daily[days - n]}"/>
                        <tr>
                            <th scope="row"><time datetime="${point.day}">${fn:substring(point.day,5,10)}</time></th>
                            <c:choose>
                                <c:when test="${not empty summary.trackingFrom and point.day lt summary.trackingFrom}">
                                    <td colspan="4" class="muted">집계 시작 전</td>
                                </c:when>
                                <c:otherwise>
                                    <td>${point.signups}명</td>
                                    <td><fmt:formatNumber value="${point.memberViews}"/>회</td>
                                    <td><fmt:formatNumber value="${point.guestViews}"/>회</td>
                                    <td><strong><fmt:formatNumber value="${point.memberViews + point.guestViews}"/>회</strong></td>
                                </c:otherwise>
                            </c:choose>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="muted caption">가입 수는 현재 회원 기준이에요.<c:if test="${summary.unknownJoined gt 0}"> 가입일을 알 수 없는 기존 회원 ${summary.unknownJoined}명은 제외했어요.</c:if></p>
    </section>
    <div class="splits">
        <c:forTokens items="mbti,animals" delims="," var="dist">
            <section class="panel">
                <div class="panel-head"><h2>${dist eq 'mbti' ? 'MBTI별 회원' : '띠별 회원'}</h2><span class="muted">전체 ${summary.members}명</span></div>
                <c:choose>
                    <c:when test="${summary.members eq 0}"><p class="empty">아직 가입한 회원이 없어요.</p></c:when>
                    <c:otherwise>
                        <ul class="distribution">
                            <c:forEach var="item" items="${requestScope[dist]}">
                                <li>
                                    <span><c:out value="${item.label}"/></span>
                                    <progress max="${summary.members}" value="${item.total}" aria-hidden="true"></progress>
                                    <strong><fmt:formatNumber value="${item.total}"/>명</strong>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
            </section>
        </c:forTokens>
    </div>
</div>
<%@ include file="shell-end.jspf" %>
