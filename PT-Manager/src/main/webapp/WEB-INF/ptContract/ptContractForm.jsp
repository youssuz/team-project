<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>담당 회원 등록 | PT 관리 시스템</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
    	*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
    </style>
    <script>
		function ptContractCreate() {
			const form = document.contractForm;
			
			if (form.memberId.value == "") {
				alert("멤버를 선택하세요.");
				form.memberId.focus();
				return false;
			}
			if (form.startDate.value == "") {
				alert("시작 날짜를 입력하세요.");
				form.startDate.focus();
				return false;
			}
			if (form.endDate.value == "") {
				alert("종료 날짜를 입력하세요.");
				form.startDate.focus();
				return false;
			}
			if (form.dayOfTheWeek.value == "") {
				alert("요일을 선택하세요.");
				form.dayOfTheWeek.focus();
				return false;
			}
			if (form.trainingAt.value == "") {
				alert("PT 시간을 선택하세요.");
				form.trainingAt.focus();
				return false;
			}
		
			form.submit();
		}
		
		function showMember() {
			const form = document.contractForm;
			const searchId = document.getElementById("memberIdQuery").value;
			if (searchId == null) {
				form.memberId.value = "";
				return;
			}
			form.actionType.value = "searchMember";
			form.submit();
		}
		
		function selectMember(button){
			const form = document.contractForm;
			const id = document.getElementById("foundMemberId").value;
			const result = document.getElementById("memberSearchResult");
			
			const selected = button.getAttribute("aria-pressed") === "false";
			button.setAttribute("aria-pressed", String(selected));
			
		    button.classList.toggle("btn-primary", selected);
		    button.classList.toggle("btn-outline-primary", !selected);

		    result.classList.toggle("bg-primary-subtle", selected);
		    result.classList.toggle("bg-light", !selected);
			form.memberId.value = selected ? id: "";
		}
	</script>
</head>
<body>
    <div class="d-flex app-shell">
       	<%@ include file="/WEB-INF/comm/trainerSidebar.jspf" %>
		<main class="flex-grow-1 p-4 bg-light">
            <header class="p-4 mb-4 rounded-4 bg-white shadow-sm">
            		<p class="small fw-bold text-primary mb-2">MEBERSHIP MANAGEMENT</p>
                <h1 class="h2 fw-bold">담당 회원 등록</h1>
                <p class="text-muted mb-0">담당 PT 회원과의 계약을 등록하세요.</p>
            </header>
            
			<form name="contractForm" method="POST" action="<c:url value='/ptContract/create' />">
         		<c:if test="${not empty exception}">
            			<div class="alert alert-danger" role="alert"><c:out value="${exception.message}" /></div>
         		</c:if>
         		<section class="card border-0 rounded-4 shadow-sm mb-3">
	                <div class="card-body p-4">
	                    <div class="row g-3">
							<div class="col-md-6">
							    <label for="memberIdQuery" class="form-label">회원 ID 검색 *</label>
							    <div class="input-group">
							        <input type="text" id="memberIdQuery" name="memberIdQuery" class="form-control" placeholder="회원 ID 입력" autocomplete="off" maxlength="100">
							        <button type="button" id="memberSearchButton" class="btn btn-outline-primary" onClick="showMember()">조회</button>
							    </div>
							    
								<input type="hidden" id="memberId" name="memberId" value="">
							    <input type="hidden" name="actionType" value="">
							    <div id="memberSearchResult" class="border rounded p-3 mt-2 bg-light" role="status">
							  		<c:choose>
							  			<c:when test="${not empty foundMember}">
							  			    <input type="hidden" id="foundMemberId" value="<c:out value='${foundMember.userId}' />">
							  				<span><c:out value="${foundMember.name}"/></span>
							  				<span><c:out value="${foundMember.phone}"/></span>
							  				<button type="button" name="memberSelelctBtn" class="btn btn-sm btn-outline-primary ms-2" aria-pressed="false" onclick="selectMember(this)">선택</button>
							    			</c:when>
							    			<c:when test="${not empty memberException}"><c:out value='${memberException.message}'/></c:when>
							    			<c:otherwise>회원 ID를 입력하고 검색하세요.</c:otherwise>
						    			</c:choose>
							    </div>
							</div>
							
	                        <div class="col-md-6">
	                            <label for="trainerName" class="form-label">담당 트레이너</label>
	                            <input type="hidden" id="trainerId" name="trainerId" value="${curUserId}">
	                            <input class="form-control"  id="trainerName" value="<c:out value='${loginUserName}' />" disabled>
	                        </div>
	                        <div class="col-md-6">
	                            <label for="startDate" class="form-label">시작일 *</label>
	                            <input type="date" id="startDate" name="startDate" value="<c:out value='${startDate}' />" class="form-control" required>
	                        </div>
							
							<div class="col-md-6">
							    <label for="endDate" class="form-label">종료일 *</label>
							    <input type="date" id="endDate" name="endDate" value="<c:out value='${form.endDate}' />" class="form-control" required>
							</div>
	                        <fieldset class="col-12">
             	               	<legend class="fs-6">PT 요일 *</legend>
	                            <div class="form-check form-check-inline">
	                            		<input type="radio" id="day0" name="dayOfTheWeek" value="MON" class="form-check-input" >
	                            		<label for="day0" class="form-check-label">월</label></div>
	                            <div class="form-check form-check-inline">
	                            		<input type="radio" id="day1" name="dayOfTheWeek" value="TUE" class="form-check-input" >
	                            		<label for="day1" class="form-check-label">화</label></div>
	                            <div class="form-check form-check-inline">
	                            		<input type="radio" id="day2" name="dayOfTheWeek" value="WED" class="form-check-input" >
	                            		<label for="day2" class="form-check-label">수</label></div>
	                            <div class="form-check form-check-inline">
	                            		<input type="radio" id="day3" name="dayOfTheWeek" value="THU" class="form-check-input" >
	                            		<label for="day3" class="form-check-label">목</label></div>
	                            <div class="form-check form-check-inline">
	                            		<input type="radio" id="day4" name="dayOfTheWeek" value="FRI" class="form-check-input" >
	                            		<label for="day4" class="form-check-label">금</label></div>
	                            <div class="form-check form-check-inline">
	                            		<input type="radio" id="day5" name="dayOfTheWeek" value="SAT" class="form-check-input" >
	                            		<label for="day5" class="form-check-label">토</label></div>
	                            <div class="form-check form-check-inline">
	                            		<input type="radio" id="day6" name="dayOfTheWeek" value="SUN" class="form-check-input" >
	                            		<label for="day6" class="form-check-label">일</label></div>
	                        </fieldset>
	                        <div class="col-md-6">
	                            <label for="trainingAt" class="form-label">PT 시간 *</label>
	                            <input type="time" id="trainingAt" name="trainingAt" value="<c:out value='${form.trainingAt}' />" class="form-control" required>
	                        </div>
	                        <div class="col-12">
	                            <label for="note" class="form-label">메모</label>
	                            <textarea id="note" name="note" class="form-control" rows="4" placeholder="회원 목표와 진행 시 참고사항"><c:out value="${form.note}" /></textarea>
	                        </div>
	                    </div>
	                </div>
	            </section>
	            <div class="d-flex justify-content-between">
	            		<a href="<c:url value='/ptContract/list' />" class="btn btn-outline-secondary">취소</a>
	            		<button type="button" class="btn btn-primary text-nowrap" onClick="ptContractCreate()">등록</button>
	          	</div>
            </form>
        </main>
    </div>
	<script 
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js"
		integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" 
		crossorigin="anonymous"></script>
</body>
</html>
