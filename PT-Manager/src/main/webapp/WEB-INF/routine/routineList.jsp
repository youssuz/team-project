<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="activeMenu" value="list" />
<!doctype html>
<html lang="ko">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>루틴 목록 | PT 관리</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
    <style>
        *{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>

<body>
    <div class="d-flex flex-column flex-md-row min-vh-100">
		<c:choose>
		    <c:when test="${userRole eq 'MEMBER'}">
        			<%@ include file="/WEB-INF/comm/memberSidebar.jspf" %>
		    </c:when>
		    <c:when test="${userRole eq 'TRAINER'}">
        			<%@ include file="/WEB-INF/comm/trainerSidebar.jspf" %>
		    </c:when>
		    <c:when test="${userRole eq 'PTMEMBER'}">
        			<%@ include file="/WEB-INF/comm/ptMemberSidebar.jspf" %>
		    </c:when>
		</c:choose>

        <main class="flex-grow-1 p-4 overflow-auto bg-light" style="min-width: 0;">
            <header class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
                    <div>
                        <p class="small fw-bold text-primary mb-2">ROUTINE MANAGEMENT</p>
                        <h1 class="h2 fw-bold mb-2">루틴 목록</h1>
                        <p class="mb-0 text-muted">
                            ${canCreateRoutine ? '회원에게 배정할 공통 운동 루틴을 관리하세요.' : '배정된 운동 루틴을 확인하세요.'}
                        </p>
                    </div>
                    <%-- 등록 권한과 URL은 팀 Controller 및 RequestMapping에 맞춥니다. --%>
                    <c:if test="${canCreateRoutine}">
                        <a href="<c:url value='/routine/create' />" class="btn btn-primary text-nowrap">+ 루틴 등록</a>
                    </c:if>
                </div>
            </header>

            <section class="card shadow-sm border-0 rounded-4 mb-4">
                <div class="card-body p-4">
                    <%-- ListRoutineController에서 keyword로 검색한 routineList를 전달합니다. --%>
                    <form action="<c:url value='/routine/list' />" method="get" class="row g-2 align-items-end mb-4">
                        <div class="col">
                            <label for="keyword" class="form-label fw-semibold">루틴 검색</label>
                            <input type="search" id="keyword" name="keyword" class="form-control" placeholder="루틴명 입력" value="<c:out value='${keyword}' />">
                        </div>
                        <div class="col-auto">
                            <button type="submit" class="btn btn-primary">검색</button>
                        </div>
                    </form>
                    <p class="small text-muted mb-2">총 ${fn:length(routineList)}개의 루틴</p>
                    <div class="table-responsive">
                        <table class="table align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th scope="col" class="text-nowrap">번호</th>
                                    <th scope="col">루틴명</th>
                                    <th scope="col" class="text-nowrap">운동 수</th>
                                    <th scope="col">운동 부위</th>
                                    <th scope="col">생성자</th>
                                    <th scope="col" class="text-nowrap">생성일</th>
                                    <th scope="col" class="text-center text-nowrap">관리</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="routine" items="${routineList}">
                                    <%-- 상세/수정 Controller의 URL 또는 ID 파라미터명이 바뀌면 여기와 상세 화면에서 함께 변경하세요. --%>
                                    <c:url var="viewUrl" value="/routine/view">
                                        <c:param name="routineId" value="${routine.routineId}" />
                                    </c:url>
                                    <tr>
                                        <td class="py-3 text-muted"><c:out value="${routine.routineId}" /></td>
                                        <td class="py-3">
                                            <a href="<c:out value='${viewUrl}' />" class="text-dark text-decoration-none fw-semibold">
                                                <c:out value="${routine.routineName}" />
                                            </a>
                                        </td>
                                        <%-- Controller가 루틴 ID를 키로 하는 itemCounts (Map<Integer, Integer>)와
                                             중복을 제거한 bodyPartsByRoutine (Map<Integer, List<String>>)을 넘깁니다.
                                             Manager의 목록 조회 결과에 집계를 연결하면 화면에서 바로 표시됩니다. --%>
                                        <td class="text-nowrap">
                                            <c:choose>
                                                <c:when test="${itemCounts[routine.routineId] ne null}"><c:out value="${itemCounts[routine.routineId]}" />개</c:when>
                                                <c:otherwise><span class="text-muted">—</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <div class="d-flex flex-wrap gap-1">
                                                <c:forEach var="part" items="${bodyPartsByRoutine[routine.routineId]}">
                                                    <span class="badge bg-primary-subtle text-primary-emphasis fw-normal"><c:out value="${part}" /></span>
                                                </c:forEach>
                                                <c:if test="${empty bodyPartsByRoutine[routine.routineId]}"><span class="text-muted">—</span></c:if>
                                            </div>
                                        </td>
                                        <td><c:out value="${routine.creatorName}" default="—" /></td>
                                        <td class="text-nowrap"><c:out value="${routine.createdDate}" default="—" /></td>
                                        <td class="text-center">
                                            <%-- 목록은 트레이너 본인이 생성한 루틴을 반환한다는 기존 규칙을 사용합니다.
                                                 수정 Controller에서도 해당 루틴의 소유권을 확인합니다. --%>
                                            <c:if test="${canCreateRoutine}">
                                                <c:url var="modifyUrl" value="/routine/update">
                                                    <c:param name="routineId" value="${routine.routineId}" />
                                                </c:url>
                                                <a href="<c:out value='${modifyUrl}' />" class="btn btn-sm btn-outline-secondary text-nowrap">수정</a>
                                            </c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty routineList}">
                                    <tr><td colspan="7" class="text-center text-muted py-4">
                                        ${empty keyword ? '등록된 루틴이 없습니다.' : '검색 결과가 없습니다.'}
                                    </td></tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </section>
        </main>

    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>