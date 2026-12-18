<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="title" value="운영 현황"/>
<c:set var="active" value="dashboard"/>
<%@ include file="shell-start.jspf" %>
<div class="panel metrics">
    <a class="metric" href="${CP}/admin/members.do">
        <svg class="ico" aria-hidden="true"><use href="#i-users"/></svg>
        <div><span>전체 회원</span><strong><fmt:formatNumber value="${summary.members}"/><small>명</small></strong></div>
    </a>
    <a class="metric" href="${CP}/admin/stats.do#days">
        <svg class="ico" aria-hidden="true"><use href="#i-join"/></svg>
        <div><span>오늘 가입</span><strong><fmt:formatNumber value="${summary.signups}"/><small>명</small></strong></div>
    </a>
    <a class="metric" href="${CP}/admin/stats.do">
        <svg class="ico" aria-hidden="true"><use href="#i-eye"/></svg>
        <div><span>오늘 운세 조회</span><strong><fmt:formatNumber value="${summary.views}"/><small>회</small></strong></div>
    </a>
    <a class="metric" href="${CP}/admin/fortunes.do">
        <svg class="ico" aria-hidden="true"><use href="#i-layers"/></svg>
        <div><span>운세 문구</span><strong><fmt:formatNumber value="${summary.fortunes}"/><small>개</small></strong></div>
    </a>
</div>
<div class="overview">
    <%@ include file="trend.jspf" %>
    <section class="panel category-panel">
        <div class="panel-head"><h2>분야별 문구</h2></div>
        <div class="breakdown">
            <div class="ring" aria-hidden="true">
                <svg viewBox="0 0 100 100"></svg>
                <strong><fmt:formatNumber value="${summary.fortunes}"/>개</strong>
            </div>
            <ul class="category-list">
                <c:forEach var="category" items="${categories}">
                    <li data-amount="${category.total}">
                        <a href="${CP}/admin/fortunes.do?type=${category.code}">
                            <span><i></i>${category.label}</span>
                            <span><fmt:formatNumber value="${category.total}"/>개</span>
                        </a>
                    </li>
                </c:forEach>
            </ul>
        </div>
    </section>
    <nav aria-label="바로가기" class="panel shortcuts">
        <a href="${CP}/admin/members.do"><svg class="ico" aria-hidden="true"><use href="#i-users"/></svg> 회원 목록 <svg class="ico" aria-hidden="true"><use href="#i-right"/></svg></a>
        <a href="${CP}/admin/fortuneNew.do"><svg class="ico" aria-hidden="true"><use href="#i-layers"/></svg> 운세 문구 추가 <svg class="ico" aria-hidden="true"><use href="#i-right"/></svg></a>
    </nav>
</div>
<%@ include file="shell-end.jspf" %>
