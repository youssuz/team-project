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

						<dt class="col-sm-3 text-muted fw-normal">수행한 루틴</dt>
						<dd class="col-sm-9"><ptc:choose>
								<ptc:when test="${empty exerciseRecord.routineType}">-</ptc:when>
								<ptc:otherwise><ptc:out value="${exerciseRecord.routineName}" default="(삭제된 루틴)" /></ptc:otherwise>
							</ptc:choose></dd>

						<dt class="col-sm-3 text-muted fw-normal">운동 시간</dt>
						<dd class="col-sm-9"><ptc:choose>
								<ptc:when test="${empty exerciseRecord.duration}">-</ptc:when>
								<ptc:otherwise>${exerciseRecord.duration}분</ptc:otherwise>
							</ptc:choose></dd>

						<dt class="col-sm-3 text-muted fw-normal">운동량</dt>
						<dd class="col-sm-9"><ptc:out value="${exerciseRecord.amount}" default="-" /></dd>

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
								<ptc:if test="${not empty setSaveError}">
									<div class="alert alert-danger py-2">세트를 저장하지 못했습니다. <ptc:out value="${setSaveError}" /></div>
								</ptc:if>
								<ptc:if test="${setSaved}">
									<div class="alert alert-success py-2">세트를 저장했습니다.</div>
								</ptc:if>

								<%-- 운동마다: 이름, 부위, 목표 / 그 아래에 실제로 한 세트 --%>
								<ptc:forEach var="item" items="${routineDetail}" varStatus="st">
									<div class="${st.first ? '' : 'border-top'} py-3">
										<div class="d-flex flex-wrap justify-content-between align-items-start gap-2">
											<div>
												<span class="text-muted me-1">${st.count}</span>
												<strong><ptc:out value="${item.exerciseName}" /></strong>
												<ptc:forEach var="part" items="${item.bodyPartList}">
													<span class="badge rounded-pill text-bg-light border ms-1"><ptc:out value="${part}" /></span>
												</ptc:forEach>
											</div>
											<ptc:if test="${item.hasTarget}">
												<span class="small text-muted">목표 ${empty item.targetWeight ? '-' : item.targetWeight += 'kg'} × ${empty item.targetReps ? '-' : item.targetReps += '회'} × ${empty item.targetSets ? '-' : item.targetSets += '세트'}</span>
											</ptc:if>
										</div>
										<div class="mt-2">
											<ptc:choose>
												<ptc:when test="${empty item.sets}">
													<span class="small text-muted">아직 입력한 세트가 없습니다.</span>
												</ptc:when>
												<ptc:otherwise>
													<ptc:forEach var="set" items="${item.sets}">
														<span class="badge text-bg-dark fw-normal me-1 mb-1">${set.setIdx}세트 <fmt:formatNumber value="${set.weight}" pattern="#,##0.#" />kg × ${set.reps}회</span>
													</ptc:forEach>
												</ptc:otherwise>
											</ptc:choose>
										</div>
									</div>
								</ptc:forEach>

								<%-- 세트 입력 폼 (누르면 펼쳐짐, 저장 실패해서 돌아오면 펼친 채로) --%>
								<details class="border-top pt-3" ${not empty setSaveError ? 'open' : ''}>
									<summary class="btn btn-outline-dark btn-sm">세트 기록 입력/수정</summary>
									<form method="post" action="<ptc:url value='/exerciseRecord/sets' />" class="mt-3">
										<input type="hidden" name="recordId" value="${exerciseRecord.exerciseRecordId}">
										<ptc:forEach var="item" items="${routineDetail}" varStatus="st">
											<input type="hidden" name="itemId" value="${item.routineItemId}">
											<div class="mb-3">
												<div class="fw-bold small mb-2">${st.count}. <ptc:out value="${item.exerciseName}" /></div>
												<div id="sets-${item.routineItemId}">
													<ptc:choose>
														<%-- 저장된 세트가 있으면 그 값으로 --%>
														<ptc:when test="${not empty item.sets}">
															<ptc:forEach var="set" items="${item.sets}" varStatus="ss">
																<div class="set-row input-group input-group-sm mb-1">
																	<span class="input-group-text set-no">${ss.count}세트</span>
																	<input type="number" name="weight_${item.routineItemId}" class="form-control" step="0.1" min="1" max="500" placeholder="무게" value="${set.weight}">
																	<span class="input-group-text">kg</span>
																	<input type="number" name="reps_${item.routineItemId}" class="form-control" min="1" max="200" placeholder="횟수" value="${set.reps}">
																	<span class="input-group-text">회</span>
																	<button type="button" class="btn btn-outline-secondary" onclick="removeSetRow(this)">삭제</button>
																</div>
															</ptc:forEach>
														</ptc:when>
														<%-- 처음이면 목표 세트 수만큼 줄 만들고 목표 값을 미리 채워둠 (목표 없으면 빈 줄 1개) --%>
														<ptc:otherwise>
															<ptc:forEach begin="1" end="${empty item.targetSets or item.targetSets < 1 ? 1 : (item.targetSets > 10 ? 10 : item.targetSets)}" varStatus="ss">
																<div class="set-row input-group input-group-sm mb-1">
																	<span class="input-group-text set-no">${ss.count}세트</span>
																	<input type="number" name="weight_${item.routineItemId}" class="form-control" step="0.1" min="1" max="500" placeholder="무게" value="${item.targetWeight}">
																	<span class="input-group-text">kg</span>
																	<input type="number" name="reps_${item.routineItemId}" class="form-control" min="1" max="200" placeholder="횟수" value="${item.targetReps}">
																	<span class="input-group-text">회</span>
																	<button type="button" class="btn btn-outline-secondary" onclick="removeSetRow(this)">삭제</button>
																</div>
															</ptc:forEach>
														</ptc:otherwise>
													</ptc:choose>
												</div>
												<button type="button" class="btn btn-link btn-sm px-0" onclick="addSetRow(${item.routineItemId})">+ 세트 추가</button>
											</div>
										</ptc:forEach>
										<button type="submit" class="btn btn-dark btn-sm px-4">세트 저장</button>
									</form>
								</details>
							</ptc:otherwise>
						</ptc:choose>
					</div>
				</div>
			</div>
			</ptc:if>
			</div>
		</main>
	</div>
	<script>
		// 세트 줄 번호 다시 매기기 (1세트, 2세트 ...)
		function renumberSets(box) {
			box.querySelectorAll('.set-row').forEach(function (row, i) {
				row.querySelector('.set-no').textContent = (i + 1) + '세트';
			});
		}

		// 마지막 줄 복사해서 빈 줄 하나 추가
		function addSetRow(itemId) {
			var box = document.getElementById('sets-' + itemId);
			var rows = box.querySelectorAll('.set-row');
			var row = rows[rows.length - 1].cloneNode(true);
			row.querySelectorAll('input').forEach(function (input) { input.value = ''; });
			box.appendChild(row);
			renumberSets(box);
		}

		// 줄 삭제 (마지막 한 줄은 지우지 않고 값만 비움)
		function removeSetRow(btn) {
			var box = btn.closest('[id^="sets-"]');
			var rows = box.querySelectorAll('.set-row');
			if (rows.length > 1) {
				btn.closest('.set-row').remove();
			} else {
				rows[0].querySelectorAll('input').forEach(function (input) { input.value = ''; });
			}
			renumberSets(box);
		}
	</script>
</body>
</html>
