<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>담당 회원 상세 | PT 관리 시스템</title>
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
            <header class="bg-white rounded-4 shadow-sm p-4 mb-4">
                <div>
	                <p class="small fw-bold text-primary mb-2">MEBERSHIP MANAGEMENT</p>
	                <h1 class="h2 fw-bold">내 트레이너 · PT 현황</h1>
	                <p class="text-muted mb-0">담당 트레이너의 정보와 PT 현황을 확인하세요.</p>
                </div>
            </header>
            
            <div class="row g-4">
	            <div class="col-lg-7">
		            <c:choose>
		         		<c:when test="${not empty nextContract}">
		         			<section class="card border-0 rounded-4 shadow-sm bg-primary text-white mb-4">
						        <div class="card-body p-4 d-flex flex-column">
						            <h2 class="h6 fw-semibold mb-2">다음 수업</h2>
						            <p class="h3 fw-bold mb-2">
						                <c:out value="${nextClassDateFormatted}"/>
						            </p>
						        </div>
						    </section>
		         		</c:when>
						<c:when test="${not empty exception}">
		            			<div class="alert alert-danger" role="alert"><c:out value="${exception.message}" /></div>
		         		</c:when>
		         		<c:otherwise>
							<div class="alert alert-danger" role="alert">진행 중인 PT 계약이 없습니다.</div>
					    </c:otherwise>
				    </c:choose>
				    <!-- 만료 포함 PT 계약 여러 개 있을 시 -->
	                <c:forEach var="contract" items="${contractList}">
		            		<section class="card border-0 rounded-4 shadow-sm mb-3">
		                		<div class="card-body p-4 d-flex flex-column">
				                <div class="d-flex justify-content-between align-items-center mb-3">
			                        <h2 class="h5 fw-bold mb-0">${contract.tName} 트레이너 수업</h2>
		                        		<c:choose>
		                                 <c:when test="${contract.status eq 'ACTIVE'}">
		                                 	<span class="badge text-bg-primary">진행 중</span>
	                                 	</c:when>
		                                 <c:otherwise>
		                                 	<span class="badge text-bg-secondary">만료</span>
		                                 </c:otherwise>
		                            	</c:choose>
			                    </div>
			                    <dl class="member-details mb-0">
			                        <dt>계약 기간</dt>
			                        <dd><c:out value="${contract.startDate} ~ ${contract.endDate}" default="—"/></dd>
			
			                        <dt>정기 수업</dt>
			                        <dd><c:out value="매주 ${contract.dayOfWeekKo} ${contract.trainingTime}" default="—"/></dd>
			                    </dl>
		                    </div>
		            		</section>
                    </c:forEach>
	            </div>
			    <div class="col-lg-5">
		            <section class="card border-0 rounded-4 shadow-sm">
			            <c:choose>
			         		<c:when test="${not empty nextContract}">
				                <div class="card-body p-4">
				                    <div>
					                    <p class="small text-muted mb-3">담당 트레이너</p>
					                    <h2 class="h4 fw-bold mb-1"><c:out value="${trainer.name}"/></h2>
				                    		<p class="small text-decoration-none text-secondary"><c:out value="${trainer.phone}" /></p>
				                    		<p class="small text-decoration-none text-secondary"><c:out value="${trainer.email}" /></p>
				                    </div>
				                    <section class="border-top mt-4 pt-3" aria-labelledby="member-records-title">
					                    <dl class="row mb-0">
						                    <dt class="col-sm-3 mb-3">경력</dt>
						                    <dd class="col-sm-9"><c:out value="${trainer.careerYear} 년" default="—" /></dd>
						                    <dt class="col-sm-3 mb-3">소개</dt>
						                    <dd class="col-sm-9"><c:out value="${trainer.introduction}" default="—" /></dd>
					                    </dl>
				                    </section>
			                    </div>
	                    		</c:when>
	                    		<c:otherwise>
								<div class="p-4 d-flex align-items-center text-start">
									<p class="text-muted mb-0">현재 배정된 담당 트레이너가 없습니다.</p>
								</div>
					    		</c:otherwise>
	                    </c:choose>
		            </section>
		        </div>
	        </div>
        </main>
    </div>
<script 
	src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js"
	integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" 
	crossorigin="anonymous"></script>
</body>
</html>
