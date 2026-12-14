<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<c:set var="activeMenu" value="exerciseRecord" scope="request" />
<!doctype html>
<html lang="ko">
<head>
	<meta charset="utf-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>운동 기록 상세</title>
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

						<dt class="col-sm-3 text-muted fw-normal">수행한 루틴</dt>
						<dd class="col-sm-9"><c:choose>
								<c:when test="${empty exerciseRecord.routineType}">-</c:when>
								<c:otherwise><c:out value="${exerciseRecord.routineName}" default="(삭제된 루틴)" /></c:otherwise>
							</c:choose></dd>

						<dt class="col-sm-3 text-muted fw-normal">운동 시간</dt>
						<dd class="col-sm-9"><c:choose>
								<c:when test="${empty exerciseRecord.duration}">-</c:when>
								<c:otherwise>${exerciseRecord.duration}분</c:otherwise>
							</c:choose></dd>

						<dt class="col-sm-3 text-muted fw-normal">운동량</dt>
						<dd class="col-sm-9"><c:out value="${exerciseRecord.amount}" default="-" /></dd>

						<dt class="col-sm-3 text-muted fw-normal">메모</dt>
						<dd class="col-sm-9" style="white-space: pre-wrap;"><c:out value="${exerciseRecord.memo}" default="-" /></dd>
					</dl>

					<div class="d-flex gap-2 border-top pt-3 mt-3">
						<a href="<c:url value='/exerciseRecord/list?memberId=${memberId}' />" class="btn btn-outline-secondary">목록</a>
						<c:if test="${empty memberId}">	<%-- 트레이너는 수정/삭제 안 됨 --%>
						<a href="<c:url value='/exerciseRecord/update?recordId=${exerciseRecord.exerciseRecordId}' />"
							class="btn btn-dark">수정</a>
						<form method="post" action="<c:url value='/exerciseRecord/delete' />" class="ms-auto"
							onsubmit="return confirm('이 운동 기록을 삭제할까요?');">
							<input type="hidden" name="recordId" value="${exerciseRecord.exerciseRecordId}">
							<button type="submit" class="btn btn-outline-danger">삭제</button>
						</form>
						</c:if>
					</div>
				</div>
			</div>
			</div>

			<c:if test="${not empty exerciseRecord.routineType}">
			<div class="col-lg-6">
				<div class="card shadow-sm border-0 rounded-4">
					<div class="card-body p-4">
						<p class="small fw-bold text-primary mb-1">ROUTINE DETAIL</p>
						<h5 class="fw-bold mb-1"><c:out value="${exerciseRecord.routineName}" default="(삭제된 루틴)" /></h5>
						<p class="small text-muted mb-3">
							${routineHasTarget ? 'PT에서 배정받은 목표 기준' : '루틴에 들어있는 운동 (목표 무게/세트는 PT로 배정받은 경우만 나옴)'}
						</p>

						<c:choose>
							<c:when test="${routineDetailFailed}">
								<div class="alert alert-warning mb-0">루틴 정보를 불러오지 못했습니다.</div>
							</c:when>
							<c:when test="${empty routineDetail}">
								<p class="text-muted text-center py-4 mb-0">루틴에 등록된 운동이 없습니다.</p>
							</c:when>
							<c:otherwise>
								<c:if test="${param.setFailed}">
									<div class="alert alert-danger py-2">세트를 저장하지 못했습니다. 무게(1~500kg)와 횟수(1~200회)를 확인하세요.</div>
								</c:if>

								<%-- 운동마다 이름, 부위, 목표, 세트 --%>
								<c:forEach var="item" items="${routineDetail}" varStatus="st">
									<div class="${st.first ? '' : 'border-top'} py-3">
										<div class="d-flex flex-wrap justify-content-between align-items-start gap-2">
											<div>
												<span class="text-muted me-1">${st.count}</span>
												<strong><c:out value="${item.exerciseName}" /></strong>
												<c:forEach var="part" items="${item.bodyPartList}">
													<span class="badge rounded-pill text-bg-light border ms-1"><c:out value="${part}" /></span>
												</c:forEach>
											</div>
											<c:if test="${item.hasTarget}">
												<span class="small text-muted">
													목표
													<c:choose><c:when test="${empty item.targetWeight}">-</c:when><c:otherwise>${item.targetWeight}kg</c:otherwise></c:choose>
													×
													<c:choose><c:when test="${empty item.targetReps}">-</c:when><c:otherwise>${item.targetReps}회</c:otherwise></c:choose>
													×
													<c:choose><c:when test="${empty item.targetSets}">-</c:when><c:otherwise>${item.targetSets}세트</c:otherwise></c:choose>
												</span>
											</c:if>
										</div>

										<div class="mt-2">
											<c:if test="${empty item.sets}">
												<span class="small text-muted">아직 입력한 세트가 없습니다.</span>
											</c:if>
											<%-- x 누르면 삭제 --%>
											<c:forEach var="set" items="${item.sets}" varStatus="ss">
												<form method="post" action="<c:url value='/exerciseRecord/sets/delete' />" class="d-inline">
													<input type="hidden" name="recordId" value="${exerciseRecord.exerciseRecordId}">
													<input type="hidden" name="routineItemId" value="${item.routineItemId}">
													<input type="hidden" name="setIdx" value="${set.setIdx}">
													<span class="badge text-bg-dark fw-normal me-1 mb-1">
														${ss.count}세트 <fmt:formatNumber value="${set.weight}" pattern="#,##0.#" />kg × ${set.reps}회
														<c:if test="${empty memberId}"><button type="submit" class="btn-close btn-close-white ms-1 align-middle" style="font-size: .5rem;" aria-label="삭제"></button></c:if>
													</span>
												</form>
											</c:forEach>
										</div>

										<%-- 세트 추가 --%>
										<c:if test="${empty memberId}">
										<form method="post" action="<c:url value='/exerciseRecord/sets' />" class="input-group input-group-sm mt-2">
											<input type="hidden" name="recordId" value="${exerciseRecord.exerciseRecordId}">
											<input type="hidden" name="routineItemId" value="${item.routineItemId}">
											<input type="number" name="weight" class="form-control" step="0.1" min="1" max="500" placeholder="무게" value="${item.targetWeight}" required>
											<span class="input-group-text">kg</span>
											<input type="number" name="reps" class="form-control" min="1" max="200" placeholder="횟수" value="${item.targetReps}" required>
											<span class="input-group-text">회</span>
											<button type="submit" class="btn btn-outline-dark">세트 추가</button>
										</form>
										</c:if>
									</div>
								</c:forEach>
							</c:otherwise>
						</c:choose>
					</div>
				</div>
			</div>
			</c:if>
			</div>
		</main>
	</div>
	<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>
