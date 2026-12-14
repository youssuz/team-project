<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="true" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="activeMenu" value="routine" />
<!doctype html>
<html lang="ko">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>루틴 상세보기</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
	<style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>

<body>
    <div class="d-flex app-shell">
		<c:set var="isTrainer" value="${sessionScope.role eq 'TRAINER'}" />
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

        <main class="flex-grow-1 p-4 overflow-auto bg-light" style="min-width: 0;">
            <header class="p-4 mb-4 rounded-4 bg-white shadow-sm">
	            <div>
	            		<p class="small fw-bold text-primary mb-2">ROUTINE MANAGEMENT</p>
	                <h1 class="h2 fw-bold mb-2">루틴 상세보기</h1>
	        			<p class="mb-0 text-muted">공통 루틴의 기본 정보와 운동 구성을 확인하세요.</p>
	            </div>
            </header>
			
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
			
			                <c:if test="${isTrainer}">
			                    <dt class="small fw-semibold mt-3 mb-1">배정된 회원</dt>
			                    <dd class="mb-0">
			                        <c:choose>
			                            <c:when test="${empty memberList}">
			                                <span class="small text-body-secondary">배정된 회원이 없습니다.</span>
			                            </c:when>
			                            <c:otherwise>
			                                <ul class="list-unstyled d-flex flex-wrap gap-2 mb-0">
			                                    <c:forEach var="member" items="${memberList}">
			                                    		<c:url var="memberUrl" value="/routine/view">
			                                    			<c:param name="routineId" value="${routine.routineId}"/>
			                                    			<c:param name="ptContractId" value="${member.ptContractId}"/>
		                                    			</c:url>
			                                        <li class="btn btn-sm rounded-pill px-3 ${member.ptContractId eq selectedContractId ? 'btn-secondary' : 'btn-outline-secondary'}">
			                                            <a href="<c:out value='${memberUrl}'/>"><c:out value="${member.name}" /></a>
			                                        </li>
			                                    </c:forEach>
			                                </ul>
			                            </c:otherwise>
			                        </c:choose>
			                    </dd>
		                    </c:if>
		            		</dl>
	     				<c:set var="Editable" value="${routine.creatorId eq curUserId}"/>
	     				<c:choose>
	     					<c:when test="${not empty selectedContractId}"> <!-- 배정 -->
						        <div class="d-flex gap-2 border-top pt-3 mt-3 justify-content-end">
							        <c:url var="PlanModifyUrl" value="/routine/plan/update">
			                        		<c:param name="routineId" value="${routine.routineId}" />
			                        		<c:param name="ptContractId" value="${selectedContractId}" />
			                        </c:url>
							        <a href="<c:out value='${PlanModifyUrl}' />"
							           class="btn btn-outline-secondary">배정 수정</a>
							           
					           		<form method="post" action="<c:url value='/routine/plan/delete' />" class="d-inline-block"
										onsubmit="return confirm('선택한 회원의 루틴 배정을 취소할까요?');">
										<input type="hidden" name="routineId" value="${routine.routineId}">
										<input type="hidden" name="ptContractId" value="${selectedContractId}">
										<button type="submit" class="btn btn-outline-danger">배정 취소</button>
									</form>
								</div>
	     					</c:when>
	     					<c:when test="${Editable}"> <!-- 루틴 -->
	     						<div class="d-flex gap-2 border-top pt-3 mt-3 justify-content-end">
							        <c:url var="routineModifyUrl" value="/routine/update">
			                        		<c:param name="routineId" value="${routine.routineId}" />
			                        </c:url>
							        <a href="<c:out value='${routineModifyUrl}' />"
							           class="btn btn-outline-secondary">수정</a>
							           
					           		<form method="post" action="<c:url value='/routine/delete' />" class="d-inline-block"
										onsubmit="return confirm('${routine.routineName} 루틴을 삭제할까요?');">
										<input type="hidden" name="routineId" value="${routine.routineId}">
										<button type="submit" class="btn btn-outline-danger">삭제</button>
									</form>
								</div>
							</c:when>
						</c:choose>
					    <c:if test="${not empty routineDeleteError}">
			                <div class="alert alert-danger" role="alert">
			                    <c:out value="${routineDeleteError}" />
			                </div>
		            		</c:if>
		        		</div>
			    </section>
			
			    <section class="col-12 col-lg-8" aria-labelledby="routineExercisesTitle">
			        <div class="rounded-4 border bg-white p-4">
			            <h2 id="routineExercisesTitle" class="h5 fw-bold mb-3">운동 구성</h2>
			
			            <c:choose>
			                <c:when test="${empty routine.items}">
			                    <p class="text-body-secondary mb-0">등록된 운동이 없습니다.</p>
			                </c:when>
			                <c:otherwise>
			                    <ol class="list-group list-group-numbered list-group-flush border-top">
			                        <c:forEach var="item" items="${routine.items}">
			                            <li class="list-group-item d-flex align-items-baseline gap-3 px-0 py-3">
			                                <div class="text-break">
			                                    <div class="fw-semibold">
			                                    		<a href="<c:url value='/exercise/list#exercise-${item.exerciseId}'/>"
			                                    			class="link-dark link-offset-2 link-underline-opacity-0 link-underline-opacity-100-hover fw-bold">
			                                        <c:out value="${item.exerciseName}" /></a>
		                                        </div>
			                                    <c:if test="${not empty item.bodyPartList}">
			                                        <div class="small text-body-secondary mt-1">
			                                            <c:forEach var="part" items="${item.bodyPartList}" varStatus="partRow"><c:if test="${not partRow.first}"> · </c:if><c:out value="${part}" /></c:forEach>
			                                        </div>
			                                    </c:if>
			                                </div>
			                        			<c:set var="plan" value="${planMap[item.routineItemId]}"/>
			                                <c:if test="${not empty plan}">
									            <div class="col-12 col-sm-6 col-xl-5 d-flex text-end ms-auto mb-0">
									                <dl class="col-4">
									                    <dt class="small fw-normal text-body-secondary">중량</dt>
									                    <dd class="small fw-semibold text-nowrap mb-0">
									                        <c:choose>
									                            <c:when test="${plan.targetWeight ne 0}"><c:out value="${plan.targetWeight}" /> kg</c:when>
									                            <c:otherwise>—</c:otherwise>
									                        </c:choose>
									                    </dd>
									                </dl>
									                <dl class="col-4">
									                    <dt class="small fw-normal text-body-secondary">반복</dt>
									                    <dd class="small fw-semibold text-nowrap mb-0">
									                        <c:choose>
									                            <c:when test="${plan.targetReps ne 0}"><c:out value="${plan.targetReps}" />회</c:when>
									                            <c:otherwise>—</c:otherwise>
									                        </c:choose>
									                    </dd>
									                </dl>
									                <dl class="col-4">
									                    <dt class="small fw-normal text-body-secondary">세트</dt>
									                    <dd class="small fw-semibold text-nowrap mb-0">
									                        <c:choose>
									                            <c:when test="${plan.targetSets ne 0}"><c:out value="${plan.targetSets}" />세트</c:when>
									                            <c:otherwise>—</c:otherwise>
									                        </c:choose>
									                    </dd>
									                </dl>
									            </div>
									        </c:if>
			                            </li>
			                        </c:forEach>
			                    </ol>
			                </c:otherwise>
			            </c:choose>
			        </div>
			    </section>
			</div>
			
			<div class="d-flex justify-content-between mt-3">
			    <a href="<c:url value='/routine/list' />"
			       class="btn btn-outline-dark">목록</a>
			       
				<div>
	            		<c:if test="${isTrainer }">
                   		<c:url var="assignUrl" value="/routine/plan/create">
			            <c:param name="routineId" value="${routine.routineId}" /></c:url>
				        <a href="<c:out value='${assignUrl}' />"
				           class="btn btn-primary">배정</a>
                    </c:if>
			    </div>
			</div>
        </main>

    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>