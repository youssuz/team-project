<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>PT 관리 플랫폼</title>
<link href="<c:url value='/css/main.css' />" rel="stylesheet">
</head>
<body>
<div class="pub">
	<header>
		<div class="logo">PT<b>Manager</b></div>
		<nav>
			<a href="#feat">서비스 소개</a>
			<a href="#how">이용 방법</a>
			<a href="#roles">역할별 기능</a>
			<a href="#rec">루틴 추천</a>
		</nav>
		<div>
			<button class="btn" onclick="location.href='<c:url value='/user/login' />'">로그인</button>
			<button class="btn p" onclick="location.href='<c:url value='/user/register' />'">회원가입</button>
		</div>
	</header>
	
	<div class="hero">
		<h1>트레이너와 회원이 함께 만드는<br>데이터 기반 PT 기록</h1>
		<p>운동 식단 신체 기록을 한 곳에서<br>트레이너는 담당 회원의 루틴을 직접 설계하고 변화를 확인하며, 회원은 운동 기록을 한 눈에 봅니다.</p>
		<div class="row">
			<button class="btn p" onclick="location.href='<c:url value='/user/login' />'">시작하기</button>
			<button class="btn" onclick="location.hash='feat'">서비스 둘러보기</button>
		</div>
	</div>
	
	<section id="feat">
		<h2>핵심 기능</h2>
		<div class="grid g4">
			<div class="card">
				<div class="ic">🔗</div>
				<h3>트레이너-회원 연결</h3>
				<p>1:N 관계로 담당 회원을 관리하고 회원은 담당 트레이너와 연결됩니다.</p>
			</div>
			<div class="card">
				<div class="ic">📋</div>
				<h3>루틴 배정</h3>
				<p>트레이너가 작성한 루틴이 회원에게 바로 배정됩니다.</p>
			</div>
			<div class="card">
				<div class="ic">🥗</div>
				<h3>통합 기록</h3>
				<p>운동, 식단, 신체 측정 기록을 하나의 시스템에서 관리합니다.</p>
			</div>
			<div class="card">
				<div class="ic">📑</div>
				<h3>루틴 추천</h3>
				<p>PT를 이용하지 않는 회원에게도 루틴 추천 기능을 제공합니다.</p>
			</div>
		</div>
	</section>
	
	<section class="alt" id="how">
		<h2>이용 방법</h2>
		<p class="sub">3단계로 시작하세요.</p>
		<div class="grid g3 steps">
			<div class="card">
				<h3>회원가입 및 역할 선택</h3>
				<p>트레이너 / PT 회원 / 일반 회원 중 선택</p>
			</div>
			<div class="card">
				<h3>트레이너 연결</h3>
				<p>트레이너가 본인 회원을 찾아서 등록 (없어도 이용 가능)</p>
			</div>
			<div class="card">
				<h3>운동하고 기록하기</h3>
				<p>루틴 수행, 식단·신체 기록, 수행률 확인</p>
			</div>
		</div>
	</section>
	
	<section id="roles">
		<h2>역할별 맞춤 기능</h2>
		<p class="sub">역할에 따라 화면이 달라집니다.</p>
		<div class="grid roles">
			<div class="card">
				<h3>🏋️ 트레이너</h3>
				<ul>
					<li>담당 회원 목록 및 상세 관리</li>
					<li>회원별 루틴 작성/수정</li>
					<li>회원별 운동 수행 및 신체 변화 확인</li>
				</ul>
			</div>
			<div class="card">
				<h3>🙋 PT 회원</h3>
				<ul>
					<li>배정된 루틴 확인</li>
					<li>운동, 식단, 신체 기록</li>
					<li>트레이너 피드백 확인</li>
				</ul>
			</div>
			<div class="card">
				<h3>👤 일반 회원</h3>
				<ul>
					<li>트레이너 없이 독립적으로 사용</li>
					<li>나만의 루틴 관리</li>
					<li>추천 루틴 활용</li>
				</ul>
			</div>
		</div>
	</section>
	
	<section class="alt" id="rec">
		<h2>운동 기록 기반 루틴 추천</h2>
		<p class="sub">최근 수행 빈도가 낮은 부위를 분석해 해당 부위 종목을 먼저 추천합니다.</p>
		<div class="panel" style="max-width:560px">
			<div class="lbl">
				<span>가슴</span><span>주 3회</span>
			</div>
			<div class="bar">
				<i style="width:85%"></i>
			</div>
			<div class="lbl">
				<span>등</span><span>주 2회</span>
			</div>
			<div class="bar">
				<i style="width:60%"></i>
			</div>
			<div class="lbl">
				<span>
					하체<b style="color:var(--p)">← 추천 우선</b>
				</span>
				<span>주 0회</span>
			</div>
			<div class="bar">
				<i style="width:3%"></i>
			</div>
		</div>
	</section>
	
	<section class="cta">
		<h2>지금 운동 기록을 시작하세요</h2>
		<button class="btn p" onclick="location.href='<c:url value='/user/login' />'">시작하기</button>
	</section>
</div>
</body>
</html>