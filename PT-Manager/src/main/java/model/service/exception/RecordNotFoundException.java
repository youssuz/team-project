package model.service.exception;

// 운동/식단 기록이 없거나 본인 기록이 아닐 때 던지는 예외
public class RecordNotFoundException extends Exception {
	private static final long serialVersionUID = 1L;

	public RecordNotFoundException() {
		super();
	}

	public RecordNotFoundException(String message) {
		super(message);
	}
}
