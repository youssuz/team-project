<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>PTLink - PT 회원</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>
<body>
    <div class="d-flex min-vh-100">
        <%@ include file="/WEB-INF/comm/ptMemberSidebar.jspf" %>
        <div class="flex-grow-1 p-4 overflow-auto bg-light">
            <div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                <h2 class="fw-bold">안녕하세요, ${loginUserName} 회원님!</h2>
                <p class="mb-0 text-muted">트레이너가 배정한 루틴을 확인하고 수행하세요.</p>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">내 담당 트레이너</h5>
                            <div class=mb-3></div>
                            <p class="fs-5 fw-bold mb-1">${trainer.name }</p>
                            <p class="text-muted small mb-3">${trainer.phone } · ${trainer.email }</p>
                            <button class="btn btn-outline-dark btn-sm rounded-pill px-3" onclick="location.href='<c:url value='/ptContract/view'/>'">
                            	트레이너 정보
                            </button>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">PT 이용 현황</h5>
                            <div class=mb-3></div>
                            <div class="d-flex justify-content-between text-center">
                                <div><small class="text-muted">시작일</small>
                                    <p class="fs-5 fw-bold mb-0 mt-2 ">${activeContract.startDate }</p>
                                </div>
                                <div><small class="text-muted">만료일</small>
                                    <p class="fs-3 fw-bold mb-0 text-primary">${activeContract.endDate }</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">다음 PT 수업</h5>
                            <div class=mb-3></div>
                            <c:choose>
                            	<c:when test="${not empty nextClassFormatted }">
                            		<p class="fs-5 fw-bold mb-1">${nextClassFormatted }</p>
                            		<p class="text-muted small mb-0">
                            			${activeContract.tName }
                            			<c:if test="${not empty activeContract.note }">${activeContract.note }</c:if>
                            		</p>
                            	</c:when>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">오늘 기록 현황</h5>
                            <div class=mb-3></div>
                            <div class="d-flex justify-content-between text-center">
                                <div><small class="text-muted">섭취 칼로리</small>
                                    <p class="fs-5 fw-bold mb-0 text-success"><fmt:formatNumber value="${not empty intakeCalorie ? intakeCalorie : 0}" pattern="#,###" /> kcal</p>
                                </div>
                                <div><small class="text-muted">운동 시간</small>
                                    <p class="fs-5 fw-bold mb-0 text-primary">${totalDuration }분</p>
                                </div>
                            </div>
                            <div class="mt-3">
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3" onclick="location.href='<c:url value='/exerciseRecord/createForm' />'" >운동 기록 추가</button>
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3" onclick="location.href='<c:url value='/dietRecord/createForm' />'" >식단 기록 추가</button>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">신체 변화 (주간)</h5>
                            <p class="text-muted small mb-3">지난주 대비</p>
                            <c:choose>
                            	<c:when test="${not empty bodyChange }">
                            		<div class="d-flex justify-content-between text-center">
		                                <div>
		                                	<small class="text-muted">체중</small>
		                                    <p class="fw-bold mb-0 ${bodyChange.weightDiff <= 0 ? 'text-danger' : 'text-primary'}">
						                        <c:choose>
						                            <c:when test="${not empty bodyChange.weightDiff}">
						                                ${bodyChange.weightDiff > 0 ? '+' : ''}${bodyChange.weightDiff} kg
						                            </c:when>
						                            <c:otherwise>-</c:otherwise>
						                        </c:choose>
						                    </p>
		                                </div>
		                                <div>
		                                	<small class="text-muted">골격근량</small>
		                                	<p class="fw-bold mb-0 ${bodyChange.muscleDiff >= 0 ? 'text-primary' : 'text-danger'}">
						                        <c:choose>
						                            <c:when test="${not empty bodyChange.muscleDiff}">
						                                ${bodyChange.muscleDiff > 0 ? '+' : ''}${bodyChange.muscleDiff} kg
						                            </c:when>
						                            <c:otherwise>-</c:otherwise>
						                        </c:choose>
						                    </p>
		                                </div>
		                                <div>
		                                	<small class="text-muted">체지방률</small>
			                                	<p class="fw-bold mb-0 ${bodyChange.fatDiff <= 0 ? 'text-danger' : 'text-primary'}">
							                        <c:choose>
							                            <c:when test="${not empty bodyChange.fatDiff}">
							                                ${bodyChange.fatDiff > 0 ? '+' : ''}${bodyChange.fatDiff} %
							                            </c:when>
							                            <c:otherwise>-</c:otherwise>
							                        </c:choose>
							                    </p>
		                                </div>
		                            </div>
                            	</c:when>
                            	<c:otherwise>
						            <p class="text-muted small text-center py-3 mb-0">
						                지난주와 비교할 신체 기록이 부족합니다.
						            </p>
						        </c:otherwise>
                            </c:choose>
                            <div class="mt-3">
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3" onclick="location.href='<c:url value='/bodyRecord/register' />'" >신체 기록 추가</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">배정받은 루틴 목록</h5>
                            <div class=mb-3></div>
                            <div class="table-responsive">
                                <table class="table align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>루틴</th>
                                            <th>배정일</th>
                                            <th></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:choose>
                                        	<c:when test="${not empty assignedRoutineList }">
                                        		<c:forEach var="routine" items="${assignedRoutineList }">
                                        			<tr>
                                        				<td>${routine.routineName }</td>
                                        				<td>
                                        					<c:choose>
                                        						<c:when test="${not empty routine.createdDate }">
                                        							${fn:substring(routine.createdDate, 5, 7)}/${fn:substring(routine.createdDate, 8, 10)}
                                        						</c:when>
                                        						<c:otherwise>-</c:otherwise>
                                        					</c:choose>
                                        				</td>
                                        				<td>
                                        					<button type="button" class="btn btn-outline-dark btn-sm rounded-pill px-3"
						                                            onclick="location.href='<c:url value='/routine/view?routineId=${routine.routineId}'/>'">
						                                        상세 보기
						                                    </button>
                                        				</td>
                                        			</tr>
                                        		</c:forEach>
                                        	</c:when>
                                        	<c:otherwise>
						                        <tr>
						                            <td colspan="3" class="text-center text-muted py-4">
						                                배정받은 루틴이 없습니다.
						                            </td>
						                        </tr>
						                    </c:otherwise>
                                        </c:choose>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">최근 운동 기록</h5>
                            <div class=mb-3></div>
                            <div class="table-responsive">
                                <table class="table align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>날짜</th>
                                            <th>수행 루틴</th>
                                            <th>시간</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                    	<c:choose>
						                    <c:when test="${not empty recentExerciseList}">
						                        <c:forEach var="record" items="${recentExerciseList}">
						                            <tr>
						                                <td>
						                                    <fmt:formatDate value="${record.exerciseDate}" pattern="MM/dd" />
						                                </td>
						                                <td>
						                                    <c:choose>
						                                        <c:when test="${not empty record.routineName}">${record.routineName}</c:when>
						                                        <c:when test="${not empty record.routineType}">${record.routineType}</c:when>
						                                        <c:otherwise>자유 운동</c:otherwise>
						                                    </c:choose>
						                                </td>
						                                <td>${record.duration}분</td>
						                            </tr>
						                        </c:forEach>
						                    </c:when>
						                    <c:otherwise>
						                        <tr>
						                            <td colspan="3" class="text-center text-muted py-4">
						                                최근 운동 기록이 없습니다.
						                            </td>
						                        </tr>
						                    </c:otherwise>
						                </c:choose>
                                    </tbody>
                                </table>
                            </div>
                            <div class="mt-3">
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3"
                                	onclick="location.href='<c:url value='/exerciseRecord/list'/>'">
                                	기간별 조회
                               	</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>