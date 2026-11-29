<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="ptc" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<ptc:set var="activeMenu" value="exerciseRecord" scope="request" />
<!doctype html>
<html lang="ko">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>운동 기록</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet"
	integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
</head>
<body>
	<div class="d-flex min-vh-100">
		<%@ include file="/WEB-INF/comm/sidebar.jspf" %>

		<main class="flex-grow-1 p-4 overflow-auto bg-light">
			<div class="p-4 mb-4 rounded-4 bg-white shadow-sm d-flex justify-content-between align-items-center">
				<div>
					<h2 class="fw-bold mb-1">운동 기록</h2>
					<p class="mb-0 text-muted">날짜별 운동 기록을 확인하세요.</p>
				</div>
				<a href="<ptc:url value='/exerciseRecord/createForm' />" class="btn btn-dark rounded-pill px-4">기록 추가</a>
			</div>

			<ptc:if test="${searchFailed}">
				<div class="alert alert-warning"><ptc:out value="${e.message}" /></div>
			</ptc:if>

			<div class="card shadow-sm border-0 rounded-4 mb-4">
				<div class="card-body p-4">
					<form method="get" action="<ptc:url value='/exerciseRecord/list' />" class="row g-3 align-items-end">
						<div class="col-sm-4">
							<label for="startDate" class="form-label small text-muted">시작일</label>
							<input type="date" id="startDate" name="startDate" class="form-control"
								value="<ptc:out value='${param.startDate}' />">
						</div>
						<div class="col-sm-4">
							<label for="endDate" class="form-label small text-muted">종료일</label>
							<input type="date" id="endDate" name="endDate" class="form-control"
								value="<ptc:out value='${param.endDate}' />">
						</div>
						<div class="col-sm-4 d-flex gap-2">
							<button type="submit" class="btn btn-outline-dark">조회</button>
							<a href="<ptc:url value='/exerciseRecord/list' />" class="btn btn-link text-muted">초기화</a>
						</div>
					</form>
				</div>
			</div>

			<div class="card shadow-sm border-0 rounded-4">
				<div class="card-body p-4">
					<ptc:choose>
						<ptc:when test="${empty exerciseRecordList}">
							<p class="text-muted text-center py-5 mb-0">등록된 운동 기록이 없습니다.</p>
						</ptc:when>
						<ptc:otherwise>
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
										<ptc:forEach var="r" items="${exerciseRecordList}">
											<tr>
												<td><a href="<ptc:url value='/exerciseRecord/detail?recordId=${r.exerciseRecordId}' />"
													class="fw-bold text-decoration-none"><fmt:formatDate value="${r.exerciseDate}" pattern="yyyy-MM-dd" /></a></td>
												<td><ptc:choose>
														<ptc:when test="${empty r.routineType}">-</ptc:when>
														<ptc:otherwise><ptc:out value="${r.routineName}" default="(삭제된 루틴)" /></ptc:otherwise>
													</ptc:choose></td>
												<td><ptc:choose>
														<ptc:when test="${empty r.duration}">-</ptc:when>
														<ptc:otherwise>${r.duration}분</ptc:otherwise>
													</ptc:choose></td>
												<td><ptc:out value="${r.amount}" default="-" /></td>
												<td class="text-muted text-truncate" style="max-width: 280px;"><ptc:out value="${r.memo}" /></td>
											</tr>
										</ptc:forEach>
									</tbody>
								</table>
							</div>
						</ptc:otherwise>
					</ptc:choose>
				</div>
			</div>
		</main>
	</div>
</body>
</html>
