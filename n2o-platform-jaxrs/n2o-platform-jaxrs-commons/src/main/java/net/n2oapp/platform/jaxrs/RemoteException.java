package net.n2oapp.platform.jaxrs;

import java.util.Arrays;
import java.util.Objects;

/**
 * Исключение со стектрейсом исключения, произошедшего на удаленном REST сервере
 */
public class RemoteException extends RuntimeException {
    private static final String LINE_TERMINATORS = "\n\r\u0085\u2028\u2029";
    private static final long serialVersionUID = 4938245199690655790L;

    public RemoteException(String[] stackTrace) {
        super(stackTrace[0]);
        setStackTrace(Arrays.stream(stackTrace).map(RemoteException::parseFrame)
                .filter(Objects::nonNull).toArray(StackTraceElement[]::new));
    }

    private static StackTraceElement parseFrame(String stackTraceFrame) {
        if (stackTraceFrame == null) {
            return null;
        }
        String frame = stackTraceFrame.replace("\tat ", "").trim();
        int openingParen = frame.indexOf('(');
        int closingParen = frame.length() - 1;
        if (openingParen < 1 || frame.charAt(closingParen) != ')') {
            return null;
        }

        int methodSeparator = frame.lastIndexOf('.', openingParen - 1);
        int lineNumberSeparator = frame.indexOf(':', openingParen + 1);
        if (methodSeparator <= 0 || methodSeparator == openingParen - 1
                || lineNumberSeparator <= openingParen + 1 || lineNumberSeparator >= closingParen - 1) {
            return null;
        }

        for (int index = 0; index < lineNumberSeparator; index++) {
            if (LINE_TERMINATORS.indexOf(frame.charAt(index)) >= 0) {
                return null;
            }
        }

        int lineNumber = 0;
        for (int index = lineNumberSeparator + 1; index < closingParen; index++) {
            int digit = frame.charAt(index) - '0';
            if (digit < 0 || digit > 9 || lineNumber > (Integer.MAX_VALUE - digit) / 10) {
                return null;
            }
            lineNumber = lineNumber * 10 + digit;
        }

        String className = frame.substring(0, methodSeparator);
        String methodName = frame.substring(methodSeparator + 1, openingParen);
        String fileName = frame.substring(openingParen + 1, lineNumberSeparator);
        return new StackTraceElement(className, methodName, fileName, lineNumber);
    }
}
