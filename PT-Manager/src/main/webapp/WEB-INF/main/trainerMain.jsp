<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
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
                        <div class="card-body"><small class="text-muted">담당 PT 회원</small>
                            <p class="fs-3 fw-bold mb-0 ">12명</p>
                        </div>
                    </div>
                </div>
                <div class="col-6 col-lg-3">
                    <div class="card border-0 shadow-sm rounded-4">
                        <div class="card-body"><small class="text-muted">오늘 PT 수업</small>
                            <p class="fs-3 fw-bold mb-0 text-primary">4건</p>
                        </div>
                    </div>
                </div>
                <div class="col-6 col-lg-3">
                    <div class="card border-0 shadow-sm rounded-4">
                        <div class="card-body"><small class="text-muted">루틴 미배정 회원</small>
                            <p class="fs-3 fw-bold mb-0 text-danger">2명</p>
                        </div>
                    </div>
                </div>
                <div class="col-6 col-lg-3">
                    <div class="card border-0 shadow-sm rounded-4">
                        <div class="card-body"><small class="text-muted">곧 만료 (7일 이내)</small>
                            <p class="fs-3 fw-bold mb-0 text-warning">3명</p>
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
                                            <th>남은 횟수</th>
                                            <th>만료일</th>
                                            <th>최근 운동</th>
                                            <th></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr>
                                            <td>박지민</td>
                                            <td>7회</td>
                                            <td>12/31</td>
                                            <td>어제</td>
                                            <td>
                                                <button class="btn btn-outline-dark px-3" onClick="#">자세히 보기</button>
                                            </td>
                                        </tr>
                                        <tr>
                                            <td>이서준</td>
                                            <td>2회</td>
                                            <td>12/05</td>
                                            <td>3일 전</td>
                                            <td>
                                                <button class="btn btn-outline-dark px-3" onClick="#">자세히 보기</button>
                                            </td>
                                        </tr>
                                        <tr>
                                            <td>최하은</td>
                                            <td>15회</td>
                                            <td>02/28</td>
                                            <td>오늘</td>
                                            <td>
                                                <button class="btn btn-outline-dark px-3" onClick="#">자세히 보기</button>
                                            </td>
                                        </tr>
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
                                        <tr>
                                            <td>14:00</td>
                                            <td>박지민</td>
                                        </tr>
                                        <tr>
                                            <td>16:00</td>
                                            <td>최하은</td>
                                        </tr>
                                        <tr>
                                            <td>19:00</td>
                                            <td>이서준</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">시스템 추천 루틴</h5>
                            <p class="text-muted small mb-3">추천 루틴을 받아 쓰면 직접 하나하나 지정하지 않아도 됩니다.</p>
                            <div class="mb-2 small text-muted">박지민 님 · 최근 하체 수행 빈도 낮음</div>
                            <div class="alert alert-warning py-2 small">최근 2주간 <b>하체</b> 수행 빈도가 낮아 하체 종목을 우선 추천합니다. (신체 정보 참고)</div>
                            <ul class="list-group list-group-flush mb-3">
                                <li class="list-group-item d-flex justify-content-between py-3"><span>스쿼트</span><span class="badge bg-secondary">4세트 × 10회 · 60kg</span></li>
                                <li class="list-group-item d-flex justify-content-between py-3"><span>레그 프레스</span><span class="badge bg-secondary">3세트 × 12회 · 100kg</span></li>
                                <li class="list-group-item d-flex justify-content-between py-3"><span>레그 컬</span><span class="badge bg-secondary">3세트 × 15회 · 30kg</span></li>
                            </ul>
                            <button class="btn btn-dark btn-sm rounded-pill px-3">회원에게 바로 배정</button>
                            <button class="btn btn-outline-dark btn-sm rounded-pill px-3">수정 후 배정</button>
                        </div>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">내 루틴 템플릿</h5>
                            <p class="text-muted small mb-3">저장해 다른 회원에게도 제공</p>
                            <ul class="list-group list-group-flush">
                                <li class="list-group-item d-flex justify-content-between py-3"><span>초보자 전신 루틴</span>
                                    <button class="btn btn-outline-dark btn-sm rounded-pill px-3">배정</button>
                                </li>
                                <li class="list-group-item d-flex justify-content-between py-3"><span>하체 집중 루틴</span>
                                    <button class="btn btn-outline-dark btn-sm rounded-pill px-3">배정</button>
                                </li>
                            </ul>
                            <div class="mt-3">
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3">현재 루틴을 템플릿으로 저장</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-12">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">회원 루틴 관리</h5>
                            <p class="text-muted small mb-3">회원별 필터링 · 회원이 직접 만든 루틴도 조회</p>
                            <div class="mb-3">
                                <select class="form-select">
                                    <option>전체 회원</option>
                                    <option>박지민</option>
                                    <option>이서준</option>
                                    <option>최하은</option>
                                </select>
                            </div>
                            <div class="table-responsive">
                                <table class="table align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>회원</th>
                                            <th>루틴</th>
                                            <th>작성</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr>
                                            <td>박지민</td>
                                            <td>하체 루틴 A</td>
                                            <td>트레이너</td>
                                        </tr>
                                        <tr>
                                            <td>이서준</td>
                                            <td>맨몸 루틴</td>
                                            <td>회원</td>
                                        </tr>
                                        <tr>
                                            <td>최하은</td>
                                            <td>가슴·삼두 루틴</td>
                                            <td>트레이너</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                            <div class="mt-3">
                                <button class="btn btn-dark btn-sm rounded-pill px-3">+ 루틴 작성</button>
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3">수정</button>
                                <button class="btn btn-outline-danger btn-sm rounded-pill px-3">삭제</button>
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