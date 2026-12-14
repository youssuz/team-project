<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<c:set var="activeMenu" value="exerciseRecord" scope="request" />
<!doctype html>
<html lang="ko">
<head>
	<meta charset="utf-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>운동 기록</title>
	<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet"
		integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
	<style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>
<body>
	<div class="d-flex min-vh-100">
		<c:choose>
    		<c:when test="${sessionScope.role eq 'TRAINER'}">
		        <%@ include file="/WEB-INF/comm/trainerSidebar.jspf" %>
		    </c:when>
		    <c:when test="${sessionScope.role eq 'PTMEMBER'}">
		        <%@ include file="/WEB-INF/comm/ptMemberSidebar.jspf" %>
		    </c:when>
		    <c:otherwise>
		        <%@ include file="/WEB-INF/comm/memberSidebar.jspf" %> 
		    </c:otherwise>
		</c:choose>

		<main class="flex-grow-1 p-4 overflow-auto bg-light">
			<div class="p-4 mb-4 rounded-4 bg-white shadow-sm d-flex justify-content-between align-items-center">
				<div>
					<h2 class="fw-bold mb-1">운동 기록</h2>
					<c:choose>
						<c:when test="${not empty memberId}"><p class="mb-0 text-muted"><c:out value="${memberId}" /> 회원의 운동 기록입니다.</p></c:when>
						<c:otherwise><p class="mb-0 text-muted">날짜별 운동 기록을 확인하세요.</p></c:otherwise>
					</c:choose>
				</div>
				<c:if test="${empty memberId}">	<%-- 트레이너는 조회만 --%>
					<a href="<c:url value='/exerciseRecord/createForm' />" class="btn btn-dark rounded-pill px-4">기록 추가</a>
				</c:if>
			</div>

			<c:if test="${searchFailed}">
				<div class="alert alert-warning"><c:out value="${exception.message}" /></div>
			</c:if>

			<div class="card shadow-sm border-0 rounded-4 mb-4">
				<div class="card-body p-4">
					<form method="get" action="<c:url value='/exerciseRecord/list' />" class="row g-3 align-items-end">
						<input type="hidden" name="memberId" value="<c:out value='${memberId}' />">
						<div class="col-sm-4">
							<label for="startDate" class="form-label small text-muted">시작일</label>
							<input type="date" id="startDate" name="startDate" class="form-control"
								value="<c:out value='${param.startDate}' />">
						</div>
						<div class="col-sm-4">
							<label for="endDate" class="form-label small text-muted">종료일</label>
							<input type="date" id="endDate" name="endDate" class="form-control"
								value="<c:out value='${param.endDate}' />">
						</div>
						<div class="col-sm-4 d-flex gap-2">
							<button type="submit" class="btn btn-outline-dark">조회</button>
							<a href="<c:url value='/exerciseRecord/list?memberId=${memberId}' />" class="btn btn-link text-muted">초기화</a>
						</div>
					</form>
				</div>
			</div>

			<div class="card shadow-sm border-0 rounded-4">
				<div class="card-body p-4">
					<c:choose>
						<c:when test="${empty exerciseRecordList}">
							<p class="text-muted text-center py-5 mb-0">등록된 운동 기록이 없습니다.</p>
						</c:when>
						<c:otherwise>
							<div class="table-responsive">
								<table class="table table-hover align-middle mb-0">
									<thead>
										<tr>
											<th scope="col">날짜</th>
											<th scope="col">수행한 루틴</th>
											<th scope="col">운동 시간</th>
											<th scope="col">운동량</th>
											<th scope="col">메모</th>
										</tr>
									</thead>
									<tbody>
										<c:forEach var="r" items="${exerciseRecordList}">
											<tr>
												<td><a href="<c:url value='/exerciseRecord/detail?recordId=${r.exerciseRecordId}&memberId=${memberId}' />"
													class="fw-bold text-decoration-none"><fmt:formatDate value="${r.exerciseDate}" pattern="yyyy-MM-dd" /></a></td>
												<td><c:choose>
														<c:when test="${empty r.routineType}">-</c:when>
														<c:otherwise><c:out value="${r.routineName}" default="(삭제된 루틴)" /></c:otherwise>
													</c:choose></td>
												<td><c:choose>
														<c:when test="${empty r.duration}">-</c:when>
														<c:otherwise>${r.duration}분</c:otherwise>
													</c:choose></td>
												<td><c:out value="${r.amount}" default="-" /></td>
												<td class="text-muted text-truncate" style="max-width: 280px;"><c:out value="${r.memo}" /></td>
											</tr>
										</c:forEach>
									</tbody>
								</table>
							</div>
						</c:otherwise>
					</c:choose>
				</div>
			</div>
			<c:if test="${not empty memberId}">
				<div class="d-flex justify-content-between mt-3">
				    <a href="<c:url value='/ptContract/list' />" class="btn btn-outline-dark">목록</a>
		       </div>
	       </c:if>
		</main>
	</div>
	<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>