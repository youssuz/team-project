<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="activeMenu" value="routine" />
<!doctype html>
<html lang="ko">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>루틴 배정하기</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
	<style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>

<body>
    <div class="d-flex app-shell">
     	<%@ include file="/WEB-INF/comm/trainerSidebar.jspf" %>

        <main class="flex-grow-1 p-4 overflow-auto bg-light" style="min-width: 0;">
            <header class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                    <div>
                    	<p class="small fw-bold text-primary mb-2">ROUTINE MANAGEMENT</p>
                        <h1 class="h2 fw-bold mb-2">루틴 배정</h1>
                			<p class="mb-0 text-muted">담당 멤버에게 루틴과 목표치를 배정합니다.</p>
                    </div>
            </header>
			<form name="routinePlanForm" method="POST" action="<c:url value='/routine/plan/create' />">
            		<input type="hidden" name="routineId" value="<c:out value='${routine.routineId}' />">
            			<c:if test="${not empty exception}">
		                <div class="alert alert-danger" role="alert">
		                    <c:out value="${exception.message}" />
		                </div>
		            </c:if>
				<div class="row g-3 align-items-start">

				    <section class="col-12 col-lg-4">
				        <div class="rounded-4 border bg-white p-4">
				            <h2 id="routineInfoTitle" class="h4 fw-bold text-break mb-1">
				            		<c:out value="${routine.routineName}" default="루틴 정보" />
				            </h2>
				            <p class="small text-body-secondary mb-3">
				                <c:out value="${routine.creatorName}" default="—" />
				                <span aria-hidden="true"> · </span>
				                <c:out value="${routine.createdDate}" default="—" />
				            </p>
				
				            <dl class="mb-0">
				                <dt class="small fw-semibold mb-1">메모</dt>
				                <dd class="bg-body-tertiary border border-secondary-subtle rounded-3 p-3 text-break mb-0"
				                    style="white-space: pre-wrap;"><c:out value="${routine.note}" default="—" /></dd>
				            </dl>
				            <label for="ptContractId" class="form-label d-block small fw-semibold mt-4 mb-1">담당 회원</label>
			                <select id="ptContractId" name="ptContractId" class="form-select" required>
	                            <option value="">회원 선택</option>
	                            <c:forEach var="member" items="${memberList}">
	                                <option value="<c:out value='${member.key}'/>">
	                                    <c:out value="${member.value}" />
	                                </option>
	                            </c:forEach>
	                        </select>
			        		</div>
				    </section>
				
				    <section class="col-12 col-lg-8" aria-labelledby="routineExercisesTitle">
				        <div class="rounded-4 border bg-white p-4">
				            <h2 id="routineExercisesTitle" class="h5 fw-bold mb-3">운동 별 목표</h2>
				
				            <c:choose>
				                <c:when test="${empty routine.items}">
				                    <p class="text-body-secondary mb-0">등록된 운동이 없습니다.</p>
				                </c:when>
				                <c:otherwise>
				                    <ol class="list-group list-group-numbered list-group-flush border-top">
				                        <c:forEach var="item" items="${routine.items}" varStatus="row">
				                        <c:set var="plan" value="${plans[item.routineItemId]}" />
				                        
				                            <li class="	list-group-item d-flex flex-wrap align-items-center gap-2 px-0 py-3">
				                                <input type="hidden" name="routineItemId" value="<c:out value='${item.routineItemId}' />">
				                                <div class="col text-break">
				                                    <div class="fw-semibold text-nowrap">
				                                        <c:out value="${item.exerciseName}" />
				                                    </div>
				                                    <c:if test="${not empty item.bodyPartList}">
				                                        <div class="small text-body-secondary mt-1 text-nowrap">
				                                            <c:forEach var="part" items="${item.bodyPartList}" varStatus="partRow"><c:if test="${not partRow.first}"> · </c:if><c:out value="${part}" /></c:forEach>
				                                        </div>
				                                    </c:if>
			                                		</div>
		                                        <div class="row g-2 col-12 col-sm-7 col-xl-5 col-xxl-4 ms-auto">
		                                            <div class="col-4">
		                                                <label for="weight-${row.index}" class="form-label small">중량 (kg)</label>
		                                                <input id="weight-${row.index}" name="targetWeight"
		                                                       class="form-control form-control-sm text-end" type="number" min="0" step="any" placeholder="0"
		                                                       value="<c:out value='${plan.targetWeight}' />">
		                                            </div>
		                                            <div class="col-4">
		                                                <label for="reps-${row.index}" class="form-label small">반복 (회)</label>
		                                                <input id="reps-${row.index}" name="targetReps"
		                                                       class="form-control form-control-sm text-end" type="number" min="1" step="1" placeholder="1"
		                                                       value="<c:out value='${plan.targetReps}' />">
		                                            </div>
		                                            <div class="col-4">
		                                                <label for="sets-${row.index}" class="form-label small">세트</label>
		                                                <input id="sets-${row.index}" name="targetSets"
		                                                       class="form-control form-control-sm text-end" type="number" min="1" step="1" placeholder="1"
		                                                       value="<c:out value='${plan.targetSets}' />">
		                                            </div>
		                                        </div>
				                            </li>
				                        </c:forEach>
				                    </ol>
				                </c:otherwise>
				            </c:choose>
				        </div>
				    </section>
				</div>
			</form>
			<div class="d-flex justify-content-between mt-3">
			    <a href="<c:url value='/routine/list' />"
			       class="btn btn-outline-dark">목록</a>
			       
				<div>
                     <c:url var="cancleUrl" value="/routine/view">
                         <c:param name="routineId" value="${routine.routineId}" />
                     </c:url>
				    <a href="<c:out value='${cancleUrl }' />" class="btn btn-outline-dark">취소</a>
					<button type="button" class="btn btn-primary" onclick="routinePlanCreate()">등록</button>
				</div>
			</div>
        </main>

    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
	<script>
	    function routinePlanCreate() {
	        const form = document.forms["routinePlanForm"];
			const memberSelect = form.elements["ptContractId"];
	        if (memberSelect.value === "") {
	            alert("배정 멤버를 선택하세요.");
	            memberSelect.focus();
	            return;
	        }
	
	        form.requestSubmit();
	    }
    </script>
</body>
</html>