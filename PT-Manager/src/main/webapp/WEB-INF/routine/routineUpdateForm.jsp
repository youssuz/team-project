<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="루틴 등록" />
<c:set var="activeMenu" value="routine" />
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>루틴 수정</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>
<body>
    <div class="d-flex app-shell">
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

        <main class="flex-grow-1 p-4 bg-light">
           <header class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                <p class="small fw-bold text-primary mb-2">ROUTINE MANAGEMENT</p>
                <h1 class="h2 fw-bold">루틴 수정</h1>
                <p class="mb-0 text-muted mb-0">루틴의 기본 정보와 운동 목록을 수정하세요.</p>
           </header>

            <form name="routineUpdateForm" method="POST" action="<c:url value='/routine/update' />">
            		<input type="hidden" name="routineId" value="${routine.routineId}">
                <c:if test="${not empty exception}">
            			<div class="alert alert-danger" role="alert"><c:out value="${exception.message}" /></div>
         		</c:if>
      		    <div class="card border-0 rounded-4 shadow-sm">
                		<div class="card-body p-4">
                			<div class="row g-3">
               				<section class="col-12 col-lg-6">
				                <div class="mb-3">
				                		<input type="hidden" name="routineId" value="${routine.routineId}">
				                    <label for="routineName" class="form-label">루틴명</label>
				                    <input id="routineName" name="routineName" class="form-control"
				                           value="<c:out value='${routine.routineName}' />" required>
				                </div>
				                
				                	<div class="mb-3">
		                            <label for="createDate" class="form-label">생성 날짜</label>
		                            <input type="date" id="createdDate" name="createdDate" value="<c:out value='${routine.createdDate}' />" class="form-control" disabled>
		                        </div>
		                        
				                <div>
				                    <label for="note" class="form-label">메모</label>
				                    <textarea id="note" name="note" class="form-control" rows="4" placeholder="루틴 진행 시 참고사항"><c:out value="${routine.note}" /></textarea>
				                </div>
							</section>
				            <section class="col-12 col-lg-6">
				                <fieldset>
				                    <legend class="form-label fs-6 fw-normal lh-base float-none">운동 구성</legend>
				                    <div id="exerciseRows">
				                        <c:forEach var="item" items="${routine.items}" varStatus="status">
				                            <div class="exercise-row input-group input-group-sm flex-nowrap mb-2">
											    <span class="row-number input-group-text">${status.count}</span>
												<input type="hidden" name="routineItemId" value="${item.routineItemId}">
											    <input type="hidden" name="exerciseId" data-field="exerciseId" value="${item.exerciseId}">
							                    <span class="form-control text-truncate">
									                 <c:out value="${item.exerciseName}" />
									             </span>
											    <button type="button" class="btn btn-outline-secondary"
											            data-move="-1" onclick="moveExercise(this, -1)" aria-label="운동 위로 이동">↑</button>
											    <button type="button" class="btn btn-outline-secondary"
											            data-move="1" onclick="moveExercise(this, 1)" aria-label="운동 아래로 이동">↓</button>
											    <button type="button" class="btn btn-outline-danger"
												            data-remove onclick="removeExercise(this)" aria-label="운동 삭제">×</button>	    
								            </div>
							             </c:forEach>
							             <template id="newExercise">
									        <div class="exercise-row input-group input-group-sm flex-nowrap mb-2">
									            <span class="row-number input-group-text"></span>
									            <input type="hidden" name="routineItemId" value="">
									            <input type="hidden" name="exerciseId"
									                   data-field="exerciseId" value="">
									
											    <div class="dropdown form-control p-0">
											        <button type="button"
											                class="btn btn-sm dropdown-toggle d-flex align-items-center gap-2 w-100 text-start"
											                data-bs-toggle="dropdown" aria-expanded="false"
											                aria-label="운동 ${index + 1} 선택">
											            <span class="exercise-label">운동 선택</span>
											        </button>
											
											        <ul class="dropdown-menu w-100">
											            <c:forEach var="exercise" items="${exerciseList}">
											                <li>
											                    <button type="button" class="dropdown-item text-wrap text-break"
											                    			onclick="selectExercise(this)"
											                            data-exercise-id="<c:out value='${exercise.exerciseId}' />">
											                        <span class="d-block">
											                            <span class="exercise-option-name fw-semibold"><c:out value="${exercise.exerciseName}" /></span>
											                            <c:if test="${not empty exercise.bodyPartList}">
											                                <span class="badge text-bg-light"><c:out value="${exercise.bodyPartList}" /></span>
											                            </c:if>
											                        </span>
											                        <c:if test="${not empty exercise.description}">
											                            <small class="d-block text-body-secondary"><c:out value="${exercise.description}" /></small>
											                        </c:if>
											                    </button>
											                </li>
											            </c:forEach>
											        </ul>
											    </div>
 												<button type="button" class="btn btn-outline-secondary"
											            data-move="-1" onclick="moveExercise(this, -1)" aria-label="운동 위로 이동">↑</button>
											    <button type="button" class="btn btn-outline-secondary"
											            data-move="1" onclick="moveExercise(this, 1)" aria-label="운동 아래로 이동">↓</button>
											    <button type="button" class="btn btn-outline-danger"
												            data-remove onclick="removeExercise(this)" aria-label="운동 삭제">×</button>
								            </div>
							            </template>
			               	 		</div>
				                    <button type="button" id="addExercise" class="btn btn-outline-secondary"
			                    			onclick="addExerciseRow()">+ 운동 추가</button>
				                </fieldset>
			                </section>
         		        </div>
					</div>
				</div>
                <div class="d-flex justify-content-between mt-3">
                    <a href="<c:url value='/routine/list' />" class="btn btn-outline-dark">취소</a>
                    <button type="submit" class="btn btn-primary">수정</button>
                </div>
            </form> 	
        </main>
    </div>
	<script 
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js"
		integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" 
		crossorigin="anonymous"></script>
	<script src="https://cdn.jsdelivr.net/npm/sortablejs@1.15.6/Sortable.min.js"></script>
	<script>
    const exerciseRows = document.getElementById("exerciseRows");
    const exerciseRowTemplate = document.getElementById("newExercise");

    // 수정 전 유효성 검사
    document.forms.routineUpdateForm.addEventListener("submit", function(event) {

        if (this.elements.routineName.value.trim() === "") {
            event.preventDefault();
            alert("루틴명을 입력하세요.");
            this.elements.routineName.focus();
            return;
        }

        const exerciseIds =
            exerciseRows.querySelectorAll('[name="exerciseId"]');

        const hasExercise = Array.from(exerciseIds)
            .some(input => input.value !== "");

        if (!hasExercise) {
            event.preventDefault();
            alert("운동을 하나 이상 선택하세요.");

            const firstDropdown =
                exerciseRows.querySelector(".dropdown-toggle");

            (firstDropdown || document.getElementById("addExercise")).focus();
        }
    });

    // 운동 순서 번호 다시 부여
    function renumberRows() {
        const rows = exerciseRows.querySelectorAll(".exercise-row");

        rows.forEach((row, index) => {
            row.querySelector(".row-number").textContent = index + 1;

            const dropdown = row.querySelector(".dropdown-toggle");

            if (dropdown) {
                dropdown.setAttribute(
                    "aria-label", "운동 " + (index + 1) + " 선택"
                );
            }
        });
    }
    
    // 운동 추가
    function addExerciseRow() {
        const row =
            exerciseRowTemplate.content.firstElementChild.cloneNode(true);

        exerciseRows.append(row);

        renumberRows();

        row.querySelector(".dropdown-toggle").focus();
    }

    // 운동 순서 변경
    function moveExercise(button, direction) {
        const row = button.closest(".exercise-row");

        const neighbor = direction === -1
            ? row.previousElementSibling
            : row.nextElementSibling;

        if (!neighbor) return;

        if (direction === -1) {
            neighbor.before(row);
        } else {
            neighbor.after(row);
        }

        renumberRows();
        button.focus();
    }

    // 운동 삭제
    function removeExercise(button) {
        button.closest(".exercise-row").remove();
        renumberRows();
    }

    // 새로 추가한 운동 선택
    function selectExercise(button) {
        const row = button.closest(".exercise-row");

        row.querySelector('[data-field="exerciseId"]').value =
            button.dataset.exerciseId;

        row.querySelector(".exercise-label").textContent =
            button.querySelector(".exercise-option-name")
                  .textContent.trim();
    }
</script>
</body>
</html>
