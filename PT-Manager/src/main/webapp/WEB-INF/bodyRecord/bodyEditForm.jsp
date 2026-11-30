<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 
	신체 기록 수정 폼
	get: request 속성 bodyRecord(BodyRecordDTO) 로 기존 값 채움
	전송 파라미터: bodyId, measureDate(yyyy-mm-dd), weight, muscleMass, bodyFatRate (빈 값은 null 처리)
	오류 시 request 속성
    - updateFailed : boolean
    - exception    : ExistingBodyRecordException / BodyRecordNotFoundException / IllegalArgumentException
    - bodyRecord   : BodyRecordDTO (입력했던 값 다시 채우기용)
--%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>신체 기록 수정</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
</head>

<body>
	<div class="d-flex min-vh-100">
    	<!-- 사이드바 -->
	    <div class="d-flex flex-column flex-shrink-0 p-3 text-bg-dark" style="width: 280px;">
	        <a href="${ctx}/" class="d-flex align-items-center mb-3 mb-md-0 me-md-auto text-white text-decoration-none">
	            <span class="fs-4 fw-bold">PT Manager</span>
	        </a>
	        <hr>
	        <ul class="nav nav-pills flex-column mb-auto">
	            <li class="nav-item"><a href="${ctx}/user/main" class="nav-link text-white">홈 (대시보드)</a></li>
	            <li><a href="${ctx}/exerciseRecord/list" class="nav-link text-white">운동 기록</a></li>
	            <li><a href="${ctx}/dietRecord/list" class="nav-link text-white">식단 기록</a></li>
	            <li><a href="${ctx}/bodyRecord/list" class="nav-link active" aria-current="page">신체 변화 기록</a></li>
	            <li><a href="${ctx}/routine/recommend" class="nav-link text-white">루틴 추천</a></li>
	        </ul>
	        <hr>
	        <div class="dropdown">
	            <a href="#" class="d-flex align-items-center text-white text-decoration-none dropdown-toggle" data-bs-toggle="dropdown" aria-expanded="false">
	                <strong><c:out value="${empty sessionScope.userId ? '회원' : sessionScope.userId}" /></strong>
	            </a>
	            <ul class="dropdown-menu dropdown-menu-dark text-small shadow">
	                <li><a class="dropdown-item" href="#">프로필 설정</a></li>
	                <li><hr class="dropdown-divider"></li>
	                <li>
	                    <form method="post" action="${ctx}/user/logout" class="m-0">
	                        <button type="submit" class="dropdown-item">로그아웃</button>
	                    </form>
	                </li>
	            </ul>
	        </div>
	    </div>
	    
	    <!-- 내용 -->
	    <div class="flex-grow-1 p-4 overflow-auto bg-light">

	        <div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
	            <a href="${ctx}/bodyRecord/list" class="text-muted small text-decoration-none">&larr; 신체 기록 목록</a>
	            <h2 class="fw-bold mt-2 mb-1">신체 기록 수정</h2>
	            <p class="mb-0 text-muted">값을 비워 두면 해당 항목은 삭제(미측정)로 저장됩니다.</p>
	        </div>
	
	        <c:if test="${updateFailed}">
	            <div class="alert alert-danger rounded-4" role="alert">
	                <c:out value="${exception.message}" />
	            </div>
	        </c:if>
	
	        <div class="row">
	            <div class="col-lg-7">
	                <div class="card shadow-sm border-0 rounded-4">
	                    <div class="card-body p-4">
	                        <form id="bodyForm" method="post" action="${ctx}/bodyRecord/update" novalidate>
	                            <input type="hidden" name="bodyId" value="${bodyRecord.bodyId}">
	
	                            <div class="mb-4">
	                                <label for="measureDate" class="form-label fw-semibold">측정 날짜 <span class="text-danger">*</span></label>
	                                <input type="date" id="measureDate" name="measureDate" class="form-control" required
	                                       value="${bodyRecord.measureDate}">
	                                <div class="invalid-feedback">오늘 이전의 날짜를 선택하세요.</div>
	                            </div>
	
	                            <div class="row g-3 mb-2">
	                                <div class="col-md-4">
	                                    <label for="weight" class="form-label fw-semibold">체중</label>
	                                    <div class="input-group">
	                                        <input type="number" id="weight" name="weight" class="form-control body-value"
	                                               step="0.1" min="1" max="500" placeholder="예) 70.5" value="${bodyRecord.weight}">
	                                        <span class="input-group-text">kg</span>
	                                    </div>
	                                </div>
	                                <div class="col-md-4">
	                                    <label for="muscleMass" class="form-label fw-semibold">골격근량</label>
	                                    <div class="input-group">
	                                        <input type="number" id="muscleMass" name="muscleMass" class="form-control body-value"
	                                               step="0.1" min="1" max="200" placeholder="예) 30.2" value="${bodyRecord.muscleMass}">
	                                        <span class="input-group-text">kg</span>
	                                    </div>
	                                </div>
	                                <div class="col-md-4">
	                                    <label for="bodyFatRate" class="form-label fw-semibold">체지방률</label>
	                                    <div class="input-group">
	                                        <input type="number" id="bodyFatRate" name="bodyFatRate" class="form-control body-value"
	                                               step="0.1" min="0" max="99.9" placeholder="예) 22.4" value="${bodyRecord.bodyFatRate}">
	                                        <span class="input-group-text">%</span>
	                                    </div>
	                                </div>
	                            </div>
	                            <p id="valueError" class="text-danger small d-none">체중, 골격근량, 체지방률 중 하나 이상을 올바른 범위로 입력하세요.</p>
	                            <p class="text-muted small">골격근량·체지방률은 인바디를 측정한 날만 입력하세요.</p>
	
	                            <div class="d-flex gap-2 mt-4">
	                                <button type="submit" class="btn btn-dark px-4 py-2 fw-bold rounded-3">저장</button>
	                                <a href="${ctx}/bodyRecord/view?bodyId=${bodyRecord.bodyId}" class="btn btn-outline-secondary px-4 py-2 rounded-3">취소</a>
	                            </div>
	                        </form>
	                    </div>
	                </div>
	            </div>
	        </div>
	
	    </div>
    </div>
    
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
<script>
    // 오늘 날짜 (로컬 기준) - 미래 날짜 선택 막기, 비어 있으면 기본값으로 채움
    (function () {
        var d = new Date();
        var today = d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
        var dateInput = document.getElementById('measureDate');
        dateInput.max = today;
        if (!dateInput.value) dateInput.value = today;
    })();

    // 제출 전 검사 (서버 BodyRecordManager#validate 와 같은 규칙)
    document.getElementById('bodyForm').addEventListener('submit', function (e) {
        var ok = true;
        var dateInput = document.getElementById('measureDate');
        if (!dateInput.value || dateInput.value > dateInput.max) {
            dateInput.classList.add('is-invalid'); ok = false;
        } else {
            dateInput.classList.remove('is-invalid');
        }

        var inputs = document.querySelectorAll('.body-value');
        var filled = 0, rangeOk = true;
        inputs.forEach(function (el) {
            el.classList.remove('is-invalid');
            if (el.value !== '') {
                filled++;
                if (!el.checkValidity()) { el.classList.add('is-invalid'); rangeOk = false; }
            }
        });
        var err = document.getElementById('valueError');
        if (filled === 0 || !rangeOk) { err.classList.remove('d-none'); ok = false; }
        else { err.classList.add('d-none'); }

        if (!ok) e.preventDefault();
    });
</script>
</body>
</html>