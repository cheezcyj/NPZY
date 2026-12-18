<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="title" value="회원 관리"/>
<c:set var="active" value="members"/>
<%@ include file="shell-start.jspf" %>
<c:url var="backUrl" value="/admin/members.do">
    <c:param name="q" value="${q}"/>
    <c:param name="status" value="${status}"/>
    <c:param name="page" value="${pageNo}"/>
</c:url>
<div class="member-detail">
    <a class="btn" href="<c:out value='${backUrl}'/>">회원 목록으로</a>
    <c:if test="${not empty memberNotice}">
        <p class="notice" role="status"><c:out value="${memberNotice}"/></p>
    </c:if>
    <c:if test="${not empty memberError}">
        <p class="notice error" role="alert"><c:out value="${memberError}"/></p>
    </c:if>
    <c:if test="${not empty member}">
        <c:set var="suspended" value="${member.accountStatus eq 'SUSPENDED'}"/>
        <section class="panel">
            <div class="panel-head">
                <h2>회원 정보</h2>
                <span class="status${suspended ? ' off' : ''}">${suspended ? '이용 정지' : '정상'}</span>
            </div>
            <dl class="member-data">
                <div><dt>아이디</dt><dd><c:out value="${member.id}"/></dd></div>
                <div><dt>닉네임</dt><dd><c:out value="${member.nickname}"/></dd></div>
                <div><dt>가입일</dt><dd><c:out value="${member.joinedDate}" default="미상"/></dd></div>
                <div><dt>운세 기록</dt><dd>${member.historyCount}건</dd></div>
            </dl>
        </section>
        <section class="panel">
            <div class="panel-head">
                <h2>최근 운세 기록일</h2>
                <c:if test="${member.historyCount gt 5}"><span class="muted">최근 5건</span></c:if>
            </div>
            <c:choose>
                <c:when test="${not empty recentDates}">
                    <ol class="member-dates">
                        <c:forEach var="day" items="${recentDates}">
                            <li><time datetime="<c:out value='${day}'/>"><c:out value="${day}"/></time></li>
                        </c:forEach>
                    </ol>
                </c:when>
                <c:otherwise>
                    <p class="muted">아직 저장된 운세 기록이 없어요.</p>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="panel">
            <div class="panel-head"><h2>이용 상태 변경</h2></div>
            <p class="muted" id="status-impact">${suspended ? '정지를 해제하면 회원이 다시 로그인할 수 있어요.' : '이용을 정지하면 회원이 다음 요청부터 자동으로 로그아웃돼요. 계정과 운세 기록은 유지돼요.'}</p>
            <form action="${CP}/admin/memberStatus.do" method="post"
                  data-confirm="<c:out value='${member.id}'/> 회원의 이용${suspended ? ' 정지를 해제할까요?' : '을 정지할까요?'}">
                <input type="hidden" name="adminCsrf" value="<c:out value='${adminCsrf}'/>">
                <input type="hidden" name="id" value="<c:out value='${member.id}'/>">
                <input type="hidden" name="status" value="${suspended ? 'ACTIVE' : 'SUSPENDED'}">
                <input type="hidden" name="version" value="${member.sessionVersion}">
                <input type="hidden" name="q" value="<c:out value='${q}'/>">
                <input type="hidden" name="filterStatus" value="<c:out value='${status}'/>">
                <input type="hidden" name="page" value="${pageNo}">
                <button type="submit" class="btn ${suspended ? 'primary' : 'danger'}" aria-describedby="status-impact">${suspended ? '이용 정지 해제' : '이용 정지'}</button>
            </form>
        </section>
    </c:if>
</div>
<%@ include file="shell-end.jspf" %>
