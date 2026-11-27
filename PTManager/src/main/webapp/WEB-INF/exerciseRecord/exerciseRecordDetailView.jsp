<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="ptc" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<ptc:set var="activeMenu" value="exerciseRecord" scope="request" />
<!doctype html>
<html lang="ko">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>운동 기록 상세</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet"
	integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
</head>
<body>
	<div class="d-flex min-vh-100">
		<%@ include file="/WEB-INF/comm/sidebar.jspf" %>

		<main class="flex-grow-1 p-4 overflow-auto bg-light">
			<div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
				<h2 class="fw-bold mb-1">운동 기록 상세</h2>
				<p class="mb-0 text-muted"><fmt:formatDate value="${exerciseRecord.exerciseDate}" pattern="yyyy년 M월 d일" /></p>
			</div>

			<%-- 왼쪽: 기록 내용 / 오른쪽: 수행한 루틴 세부 내용 (화면 좁으면 위아래로) --%>
			<div class="row g-4 align-items-start">
			<div class="col-lg-6">
			<div class="card shadow-sm border-0 rounded-4">
				<div class="card-body p-4">
					<dl class="row mb-0">
						<dt class="col-sm-3 text-muted fw-normal">운동 날짜</dt>
						<dd class="col-sm-9"><fmt:formatDate value="${exerciseRecord.exerciseDate}" pattern="yyyy-MM-dd" /></dd>

						<dt class="col-sm-3 text-muted fw-normal">운동 시간</dt>
						<dd class="col-sm-9"><ptc:choose>
								<ptc:when test="${empty exerciseRecord.duration}">-</ptc:when>
								<ptc:otherwise>${exerciseRecord.duration}분</ptc:otherwise>
							</ptc:choose></dd>

						<dt class="col-sm-3 text-muted fw-normal">운동량</dt>
						<dd class="col-sm-9"><ptc:out value="${exerciseRecord.amount}" default="-" /></dd>

						<dt class="col-sm-3 text-muted fw-normal">수행한 루틴</dt>
						<dd class="col-sm-9"><ptc:choose>
								<ptc:when test="${empty exerciseRecord.routineType}">-</ptc:when>
								<ptc:otherwise><ptc:out value="${exerciseRecord.routineName}" default="(삭제된 루틴)" /></ptc:otherwise>
							</ptc:choose></dd>

						<dt class="col-sm-3 text-muted fw-normal">메모</dt>
						<dd class="col-sm-9" style="white-space: pre-wrap;"><ptc:out value="${exerciseRecord.memo}" default="-" /></dd>
					</dl>

					<div class="d-flex gap-2 border-top pt-3 mt-3">
						<a href="<ptc:url value='/exerciseRecord/list' />" class="btn btn-outline-secondary">목록</a>
						<a href="<ptc:url value='/exerciseRecord/update?recordId=${exerciseRecord.exerciseRecordId}' />"
							class="btn btn-dark">수정</a>
						<form method="post" action="<ptc:url value='/exerciseRecord/delete' />" class="ms-auto"
							onsubmit="return confirm('이 운동 기록을 삭제할까요?');">
							<input type="hidden" name="recordId" value="${exerciseRecord.exerciseRecordId}">
							<button type="submit" class="btn btn-outline-danger">삭제</button>
						</form>
					</div>
				</div>
			</div>
			</div>

			<ptc:if test="${not empty exerciseRecord.routineType}">
			<div class="col-lg-6">
				<div class="card shadow-sm border-0 rounded-4">
					<div class="card-body p-4">
						<p class="small fw-bold text-primary mb-1">ROUTINE DETAIL</p>
						<h5 class="fw-bold mb-1"><ptc:out value="${exerciseRecord.routineName}" default="(삭제된 루틴)" /></h5>
						<p class="small text-muted mb-3">
							${routineHasTarget ? 'PT에서 배정받은 목표 기준' : '루틴에 들어있는 운동 (목표 무게/세트는 PT로 배정받은 경우만 나옴)'}
						</p>

						<ptc:choose>
							<ptc:when test="${routineDetailFailed}">
								<div class="alert alert-warning mb-0">루틴 정보를 불러오지 못했습니다.</div>
							</ptc:when>
							<ptc:when test="${empty routineDetail}">
								<p class="text-muted text-center py-4 mb-0">루틴에 등록된 운동이 없습니다.</p>
							</ptc:when>
							<ptc:otherwise>
								<div class="table-responsive">
									<table class="table align-middle mb-0">
										<thead>
											<tr>
												<th scope="col">#</th>
												<th scope="col">운동</th>
												<th scope="col">부위</th>
												<ptc:if test="${routineHasTarget}">
													<th scope="col" class="text-end">무게</th>
													<th scope="col" class="text-end">횟수</th>
													<th scope="col" class="text-end">세트</th>
												</ptc:if>
											</tr>
										</thead>
										<tbody>
											<%-- getEName()이라서 EL에서는 EName으로 써야 됨 --%>
											<ptc:forEach var="p" items="${routineDetail}" varStatus="st">
												<tr>
													<td class="text-muted">${st.count}</td>
													<td class="fw-bold"><ptc:out value="${p.EName}" /></td>
													<td>
														<ptc:forEach var="part" items="${p.bodyPartList}">
															<span class="badge rounded-pill text-bg-light border me-1"><ptc:out value="${part}" /></span>
														</ptc:forEach>
														<ptc:if test="${empty p.bodyPartList}"><span class="text-muted">-</span></ptc:if>
													</td>
													<ptc:if test="${routineHasTarget}">
														<td class="text-end">${empty p.targetWeight ? '-' : p.targetWeight += 'kg'}</td>
														<td class="text-end">${p.targetReps > 0 ? p.targetReps += '회' : '-'}</td>
														<td class="text-end">${p.targetSets > 0 ? p.targetSets += '세트' : '-'}</td>
													</ptc:if>
												</tr>
											</ptc:forEach>
										</tbody>
									</table>
								</div>
							</ptc:otherwise>
						</ptc:choose>
					</div>
				</div>
			</div>
			</ptc:if>
			</div>
		</main>
	</div>
</body>
</html>
