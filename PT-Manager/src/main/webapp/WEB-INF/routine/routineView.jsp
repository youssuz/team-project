<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="activeMenu" value="list" />
<!doctype html>
<html lang="ko">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>루틴 상세보기 | PT 관리</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
	<style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>

<body>
    <div class="d-flex flex-column flex-md-row min-vh-100">
		<c:choose>
		    <c:when test="${sessionScope.role eq 'MEMBER'}">
        			<%@ include file="/WEB-INF/comm/memberSidebar.jspf" %>
		    </c:when>
		    <c:when test="${sessionScope.role eq 'TRAINER'}">
        			<%@ include file="/WEB-INF/comm/trainerSidebar.jspf" %>
		    </c:when>
		    <c:when test="${sessionScope.role eq 'PTMEMBER'}">
        			<%@ include file="/WEB-INF/comm/ptMemberSidebar.jspf" %>
		    </c:when>
		</c:choose>

        <main class="flex-grow-1 p-4 overflow-auto bg-light" style="min-width: 0;">
            <header class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                    <div>
                    		<p class="small fw-bold text-primary mb-2">ROUTINE MANAGEMENT</p>
                        <h1 class="h2 fw-bold mb-2">루틴 상세보기</h1>
                			<p class="mb-0 text-muted">공통 루틴의 기본 정보와 운동 구성을 확인합니다.</p>
                    </div>
            </header>

            <section class="card shadow-sm border-0 rounded-4 mb-4">
                <div class="card-body p-4">
                    <h2 class="h5 fw-bold mb-4">루틴 기본 정보</h2>
                    <%-- 상세 Controller는 Manager.findRoutine(routineId) 결과를 routine으로 전달합니다. --%>
                    <dl class="row mb-0">
                        <dt class="col-sm-3 mb-3">루틴 번호</dt>
                        <dd class="col-sm-9"><c:out value="${routine.routineId}" default="—" /></dd>
                        <dt class="col-sm-3 mb-3">루틴명</dt>
                        <dd class="col-sm-9"><c:out value="${routine.routineName}" default="—" /></dd>
                        <dt class="col-sm-3 mb-3">생성자</dt>
                        <dd class="col-sm-9"><c:out value="${routine.creatorName}" default="—" /></dd>
                        <dt class="col-sm-3 mb-3">생성일</dt>
                        <dd class="col-sm-9"><c:out value="${routine.createdDate}" default="—" /></dd>
                        <dt class="col-sm-3 mb-3">메모</dt>
                        <dd class="col-sm-9 mb-0" style="white-space: pre-wrap;"><c:out value="${routine.note}" default="—" /></dd>
                    		<c:if test="${canAssign}">
							<dt class="col-sm-3 mb-3">배정자</dt>
							<dd class="col-sm-9 mb-0">
								<div class="d-flex flex-wrap gap-1">
								    <c:forEach var="member" items="${memberList}">
										<span class="text-nowrap"><c:out value="${member}" />
											<c:if test="${not status.last}">,</c:if></span> <!-- 마지막에도 ,출력 해결. 배정자 추가 버튼. pt 관계 멤버 리스트 -->
									</c:forEach>
									<c:if test="${empty memberList}"><span class="text-muted">—</span></c:if>
								</div>
							</dd>
						</c:if>
                    </dl>
                </div>
            </section>

            <section class="card shadow-sm border-0 rounded-4 mb-4">
                <div class="card-body p-4">
                    <h2 class="h5 fw-bold mb-4">루틴 운동 구성</h2>
                    <%-- Manager에서 DAO의 getAllRoutineItems를 호출해 순서대로 조회하고 Controller가 routineItems를 전달합니다. --%>
                    <div class="table-responsive">
                        <table class="table align-middle">
                            <thead class="table-light">
                                <tr>
                                    <th scope="col">순서</th>
                                    <th scope="col">운동명</th>
                                    <th scope="col">운동 부위</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%-- RoutineItemDTO의 getEName(), getBNames()는 JavaBean 속성 EName, BNames로 접근합니다. --%>
                                <c:forEach var="item" items="${routineItems}" varStatus="row">
                                    <tr>
                                        <td>${row.count}</td>
                                        <td><c:out value="${item.EName}" /></td>
                                        <td><c:forEach var="part" items="${item.BNames}" varStatus="partStatus"><c:if test="${not partStatus.first}">, </c:if><c:out value="${part}" /></c:forEach><c:if test="${empty item.BNames}">—</c:if></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty routineItems}">
                                    <tr><td colspan="3" class="text-center text-muted py-4">등록된 운동이 없습니다.</td></tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </section>
            <div class="d-flex justify-content-between">
                <a href="<c:url value='/routine/list' />" class="btn btn-outline-dark">목록</a>
                <%-- 상세 Controller는 현재 사용자에게 수정 권한이 있을 때 canEditRoutine을 true로 설정합니다. --%>
                <c:if test="${canEditRoutine}">
                    <c:url var="modifyUrl" value="/routine/update">
                        <c:param name="routineId" value="${routine.routineId}" />
                    </c:url>
                    <a href="<c:out value='${modifyUrl}' />" class="btn btn-primary">수정</a>
                </c:if>
            </div>
        </main>

    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>

<<<<<<< HEAD
</html>
=======
</html>
>>>>>>> origin/main
