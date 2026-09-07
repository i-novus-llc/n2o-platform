package net.n2oapp.platform.selection.processor;

import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.TypeVariable;
import javax.lang.model.type.WildcardType;
import java.util.List;

final class TypeUtil {

    private TypeUtil() {
        throw new UnsupportedOperationException();
    }

    static boolean containsTypeVariables(TypeMirror mirror) {
        return switch (mirror) {
            case null -> false;
            case TypeVariable ignored -> true;
            case WildcardType w -> containsTypeVariables(w.getExtendsBound()) || containsTypeVariables(w.getSuperBound());
            case DeclaredType d -> d.getTypeArguments().stream().anyMatch(TypeUtil::containsTypeVariables);
            default -> false;
        };
    }

}
