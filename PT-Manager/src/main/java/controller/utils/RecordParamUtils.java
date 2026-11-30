package controller.utils;

import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/*
 * 운동/식단 기록 Controller에서 쓰는 파라미터 검사, 변환 메소드 모음
 * 값이 이상하면 화면에 띄울 메시지 넣어서 IllegalArgumentException 던짐
 *
 * 운동, 식단 컨트롤러 10개에서 parseInt, Date.valueOf 같은 변환이랑 빈 값 검사가
 * 계속 똑같이 반복돼서 여기로 모아둠
 * (검사 기준 바꿀 때도 여기 한 군데만 고치면 됨)
*/

public class RecordParamUtils {

	private RecordParamUtils() { }

	// 앞뒤 공백 제거 (빈 문자열이면 null)
	public static String trimToNull(String value) {
		if (value == null) return null;
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	// 필수 입력 검사
	public static String required(String value, String label) {
		String v = trimToNull(value);
		if (v == null) {
			throw new IllegalArgumentException(label + "을(를) 입력하세요.");
		}
		return v;
	}

	// DB 컬럼 크기(바이트) 넘는지 검사, 한글은 한 글자에 3바이트
	public static String checkBytes(String value, int maxBytes, String label) {
		if (value != null && value.getBytes(StandardCharsets.UTF_8).length > maxBytes) {
			throw new IllegalArgumentException(label + "이(가) 너무 깁니다.");
		}
		return value;
	}

	// "yyyy-MM-dd" 문자열을 Date로 변환
	public static Date toDate(String value, String label, boolean isRequired) {
		String v = trimToNull(value);
		if (v == null) {
			if (isRequired) throw new IllegalArgumentException(label + "을(를) 입력하세요.");
			return null;
		}
		try {
			return Date.valueOf(LocalDate.parse(v));
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException(label + " 형식이 올바르지 않습니다. (예: 2026-11-27)");
		}
	}

	// 날짜 + 시간(HH:mm) 합쳐서 Timestamp로 변환
	public static Timestamp toTimestamp(Date date, String time, String label) {
		String v = required(time, label);
		try {
			return Timestamp.valueOf(LocalDateTime.of(date.toLocalDate(), LocalTime.parse(v)));
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException(label + " 형식이 올바르지 않습니다. (예: 12:30)");
		}
	}

	// 정수로 변환 (빈 값이면 null)
	public static Integer toInteger(String value, String label, int min, int max) {
		String v = trimToNull(value);
		if (v == null) return null;
		try {
			int n = Integer.parseInt(v);
			if (n < min || n > max) {
				throw new IllegalArgumentException(label + "은(는) " + min + "~" + max + " 사이로 입력하세요.");
			}
			return n;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(label + "은(는) 숫자로 입력하세요.");
		}
	}

	// 실수로 변환 (빈 값이면 null)
	public static Double toDouble(String value, String label, double min, double max) {
		String v = trimToNull(value);
		if (v == null) return null;
		try {
			double n = Double.parseDouble(v);
			if (Double.isNaN(n) || n < min || n > max) {
				throw new IllegalArgumentException(label + "은(는) " + min + "~" + max + " 사이로 입력하세요.");
			}
			return n;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(label + "은(는) 숫자로 입력하세요.");
		}
	}

	// recordId 파라미터 변환
	public static long toId(String value) {
		try {
			return Long.parseLong(required(value, "기록 번호"));
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("기록 번호가 올바르지 않습니다.");
		}
	}
}