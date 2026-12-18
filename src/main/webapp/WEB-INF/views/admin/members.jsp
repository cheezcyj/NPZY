<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="title" value="회원 관리"/>
<c:set var="active" value="members"/>
<%@ include file="shell-start.jspf" %>
<section class="panel members-list" aria-label="회원 검색과 목록">
    <form class="toolbar" action="${CP}/admin/members.do" method="get" role="search">
        <div class="field member-search">
            <label for="member-query">아이디 또는 닉네임</label>
            <input id="member-query" type="search" name="q" value="<c:out value='${q}'/>" maxlength="60" autocomplete="off">
        </div>
        <div class="field">
            <label for="member-status">이용 상태</label>
            <select id="member-status" name="status">
                <option value="">전체</option>
                <option value="ACTIVE" ${status eq 'ACTIVE' ? 'selected' : ''}>정상</option>
                <option value="SUSPENDED" ${status eq 'SUSPENDED' ? 'selected' : ''}>이용 정지</option>
            </select>
        </div>
        <button type="submit" class="btn primary">검색</button>
        <c:if test="${not empty q or not empty status or not empty memberError}">
            <a class="btn" href="${CP}/admin/members.do">초기화</a>
        </c:if>
    </form>
    <c:choose>
        <c:when test="${not empty memberError}">
            <p class="notice error" role="alert"><c:out value="${memberError}"/></p>
        </c:when>
        <c:when test="${empty members}">
            <p class="empty">${empty q and empty status ? '아직 가입한 회원이 없어요.' : '조건에 맞는 회원이 없어요. 검색어나 이용 상태를 바꿔 보세요.'}</p>
        </c:when>
        <c:otherwise>
            <div class="panel-head">
                <h2>${empty q and empty status ? '전체 회원' : '검색 결과'}</h2>
                <span class="muted">총 ${total}명</span>
            </div>
            <div class="table-wrap">
                <table aria-label="회원 목록">
                    <thead>
                        <tr>
                            <th scope="col">닉네임</th>
                            <th scope="col">아이디</th>
                            <th scope="col">이용 상태</th>
                            <th scope="col">가입일</th>
                            <th scope="col">최근 운세 기록일</th>
                            <th scope="col">관리</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="row" items="${members}">
                            <c:url var="memberUrl" value="/admin/member.do">
                                <c:param name="id" value="${row.id}"/>
                                <c:param name="q" value="${q}"/>
                                <c:param name="status" value="${status}"/>
                                <c:param name="page" value="${pageNo}"/>
                            </c:url>
                            <tr>
                                <th scope="row" class="member-label">
                                    <c:out value="${row.nickname}"/>
                                    <small class="member-mobile-id muted"><c:out value="${row.id}"/></small>
                                </th>
                                <td class="member-label"><c:out value="${row.id}"/></td>
                                <td><span class="status${row.accountStatus eq 'SUSPENDED' ? ' off' : ''}">${row.accountStatus eq 'SUSPENDED' ? '이용 정지' : '정상'}</span></td>
                                <td><c:out value="${row.joinedDate}" default="미상"/></td>
                                <td><c:out value="${row.latestDate}" default="기록 없음"/></td>
                                <td><a class="btn" href="<c:out value='${memberUrl}'/>" aria-label="<c:out value='${row.id}'/> 회원 상세 보기">상세 보기</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <c:if test="${pages gt 1}">
                <nav class="pager" aria-label="회원 목록 페이지">
                    <c:if test="${pageNo gt 1}">
                        <c:url var="previousUrl" value="/admin/members.do">
                            <c:param name="q" value="${q}"/>
                            <c:param name="status" value="${status}"/>
                            <c:param name="page" value="${pageNo - 1}"/>
                        </c:url>
                        <a class="btn" href="<c:out value='${previousUrl}'/>" rel="prev">이전</a>
                    </c:if>
                    <span aria-current="page">${pageNo} / ${pages}</span>
                    <c:if test="${pageNo lt pages}">
                        <c:url var="nextUrl" value="/admin/members.do">
                            <c:param name="q" value="${q}"/>
                            <c:param name="status" value="${status}"/>
                            <c:param name="page" value="${pageNo + 1}"/>
                        </c:url>
                        <a class="btn" href="<c:out value='${nextUrl}'/>" rel="next">다음</a>
                    </c:if>
                </nav>
            </c:if>
        </c:otherwise>
    </c:choose>
</section>
<%@ include file="shell-end.jspf" %>
