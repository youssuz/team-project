<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html> 
<html>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>PTManager - 트레이너</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet">
	<style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>
<body>
    <div class="d-flex min-vh-100">
        <%@ include file="/WEB-INF/comm/trainerSidebar.jspf" %>
        <div class="flex-grow-1 p-4 overflow-auto bg-light">
            <div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                <h2 class="fw-bold">안녕하세요, ${loginUserName} 트레이너님!</h2>
                <p class="mb-0 text-muted">오늘 PT 일정과 담당 회원 현황을 확인하세요.</p>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-6 col-lg-3">
                    <div class="card border-0 shadow-sm rounded-4">
                        <div class="card-body"><small class="text-muted">현재 담당 PT 회원</small>
                            <p class="fs-3 fw-bold mb-0 ">${ptMemberCount}명</p>
                        </div>
                    </div>
                </div>
                <div class="col-6 col-lg-3">
                    <div class="card border-0 shadow-sm rounded-4">
                        <div class="card-body"><small class="text-muted">오늘 PT 수업</small>
                            <p class="fs-3 fw-bold mb-0 text-primary">${todayClassCount }건</p>
                        </div>
                    </div>
                </div>
                <div class="col-6 col-lg-3">
                    <div class="card border-0 shadow-sm rounded-4">
                        <div class="card-body"><small class="text-muted">루틴 미배정 회원</small>
                            <p class="fs-3 fw-bold mb-0 text-danger">${withoutAnyRoutineCount }명</p>
                        </div>
                    </div>
                </div>
                <div class="col-6 col-lg-3">
                    <div class="card border-0 shadow-sm rounded-4">
                        <div class="card-body"><small class="text-muted">곧 만료 (7일 이내)</small>
                            <p class="fs-3 fw-bold mb-0 text-warning">${expiringSoonCount }명</p>
                        </div>
                    </div>
                </div>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-8">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">담당 PT 회원</h5>
                            <div class=mb-3></div>
                            <div class="table-responsive">
                                <table class="table align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>이름</th>
                                            <th>시작일</th>
                                            <th>만료일</th>
                                            <th>최근 운동</th>
                                            <th></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:choose>
                                        	<c:when test="${not empty activeContractList }">
                                        		<c:forEach var="contract" items="${activeContractList }">
                                        			<tr>
                                        				<td>${contract.mName }</td>
                                        				<td>${contract.startDate }</td>
                                        				<td>${contract.endDate }</td>
                                        				<td>${not empty contract.trainingAt ? fn:replace(contract.trainingAt, 'T', ' ') : '기록 없음' }</td>
                                        			</tr>
                                        		</c:forEach>
                                        	</c:when>
                                        </c:choose>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">오늘의 PT 일정</h5>
                            <div class=mb-3></div>
                            <div class="table-responsive">
                                <table class="table align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>시간</th>
                                            <th>회원</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                    	<c:choose>
                                    		<c:when test="${not empty todayScheduleList }">
                                    			<c:forEach var="schedule" items="${todayScheduleList }">
                                    				<tr>
                                    					<td>${schedule.time }</td>
                                    					<td>${schedule.memberName }</td>
                                    				</tr>
                                    			</c:forEach>
                                    		</c:when>
                                    		<c:otherwise>
                                    			<tr>	
                                    				<td colspan="2" class="text-center text-muted py-4">
                                    					오늘 예정된 PT 수업이 없습니다.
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
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-12">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">내 루틴 템플릿</h5>
                            <p class="text-muted small mb-3">저장해 다른 회원에게도 제공</p>
                            <ul class="list-group list-group-flush">
							    <c:choose>
							        <c:when test="${not empty routineList}">
							            <c:forEach var="routine" items="${routineList}">
							                <li class="list-group-item d-flex justify-content-between align-items-center py-3">
							                    <div class="d-flex justify-content-between align-items-center">
							                        <span class="fw-semibold">${routine.routineName}</span>
							                    </div>
								                <button type="button" class="btn btn-outline-dark btn-sm rounded-pill px-3"
								                        onclick="location.href='${pageContext.request.contextPath}/routine/view?routineId=${routine.routineId}'"> 상세 보기</button>
							                </li>
							            </c:forEach>
							        </c:when>
							        <c:otherwise>
							            <li class="list-group-item text-center text-muted py-4">
							                등록된 루틴 템플릿이 없습니다.
							            </li>
							        </c:otherwise>
							    </c:choose>
							</ul>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>