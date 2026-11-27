<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="ptc" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<ptc:set var="activeMenu" value="exerciseRecord" scope="request" />
<%-- 처음 열면 DB 값, 수정 실패해서 돌아오면 사용자가 입력했던 값(param) 보여줌 --%>
<fmt:formatDate var="savedDate" value="${exerciseRecord.exerciseDate}" pattern="yyyy-MM-dd" />
<ptc:set var="recordId" value="${updateFailed ? param.recordId : exerciseRecord.exerciseRecordId}" />
<ptc:set var="selRoutine" value="${updateFailed ? param.routineType : exerciseRecord.routineType}" />
<ptc:set var="selRoutineFound" value="false" />
<!doctype html>
<html lang="ko">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>운동 기록 수정</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet"
	integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
</head>
<body>
	<div class="d-flex min-vh-100">
		<%@ include file="/WEB-INF/comm/sidebar.jspf" %>

		<main class="flex-grow-1 p-4 overflow-auto bg-light">
			<div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
				<h2 class="fw-bold mb-1">운동 기록 수정</h2>
				<p class="mb-0 text-muted">기록 내용을 고친 뒤 저장하세요.</p>
			</div>

			<ptc:if test="${updateFailed}">
				<div class="alert alert-danger">수정하지 못했습니다. <ptc:out value="${e.message}" /></div>
			</ptc:if>

			<div class="card shadow-sm border-0 rounded-4" style="max-width: 640px;">
				<div class="card-body p-4">
					<form method="post" action="<ptc:url value='/exerciseRecord/update' />">
						<input type="hidden" name="recordId" value="<ptc:out value='${recordId}' />">
						<div class="mb-3">
							<label for="exerciseDate" class="form-label fw-bold">운동 날짜</label>
							<input type="date" id="exerciseDate" name="exerciseDate" class="form-control" required
								value="<ptc:out value='${updateFailed ? param.exerciseDate : savedDate}' />">
						</div>
						<div class="mb-3">
							<label for="duration" class="form-label fw-bold">운동 시간 (분)</label>
							<input type="number" id="duration" name="duration" class="form-control" min="1" max="1440"
								value="<ptc:out value='${updateFailed ? param.duration : exerciseRecord.duration}' />">
						</div>
						<div class="mb-3">
							<label for="amount" class="form-label fw-bold">운동량</label>
							<input type="text" id="amount" name="amount" class="form-control" maxlength="100"
								value="<ptc:out value='${updateFailed ? param.amount : exerciseRecord.amount}' />">
							<div class="form-text">최대 100바이트 (한글 약 33자)</div>
						</div>
						<div class="mb-3">
							<label for="routineType" class="form-label fw-bold">수행한 루틴</label>
							<select id="routineType" name="routineType" class="form-select">
								<option value="">선택 안 함</option>
								<ptc:forEach var="rt" items="${routineList}">
									<ptc:set var="isSel" value="${selRoutine eq (rt.routineId += '')}" />
									<ptc:if test="${isSel}"><ptc:set var="selRoutineFound" value="true" /></ptc:if>
									<option value="${rt.routineId}" ${isSel ? 'selected' : ''}><ptc:out value="${rt.routineName}" default="(이름 없는 루틴)" /></option>
								</ptc:forEach>
								<%-- 저장된 루틴이 지금 목록에 없어도(PT 끝남 등) 선택된 채로 보이게 --%>
								<ptc:if test="${not empty selRoutine and not selRoutineFound}">
									<option value="<ptc:out value='${selRoutine}' />" selected><ptc:out value="${exerciseRecord.routineName}" default="(목록에 없는 루틴)" /></option>
								</ptc:if>
							</select>
						</div>
						<div class="mb-4">
							<label for="memo" class="form-label fw-bold">메모</label>
							<textarea id="memo" name="memo" class="form-control" rows="4" maxlength="500"><ptc:out value="${updateFailed ? param.memo : exerciseRecord.memo}" /></textarea>
							<div class="form-text">최대 500바이트 (한글 약 166자)</div>
						</div>
						<div class="d-flex gap-2">
							<button type="submit" class="btn btn-dark px-4">저장</button>
							<a href="<ptc:url value='/exerciseRecord/detail?recordId=${recordId}' />" class="btn btn-outline-secondary">취소</a>
						</div>
					</form>
				</div>
			</div>
		</main>
	</div>
</body>
</html>
