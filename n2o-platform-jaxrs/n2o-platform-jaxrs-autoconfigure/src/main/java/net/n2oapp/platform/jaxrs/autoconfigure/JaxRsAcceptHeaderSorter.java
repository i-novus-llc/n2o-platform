package net.n2oapp.platform.jaxrs.autoconfigure;

import org.apache.commons.lang3.StringUtils;
import org.apache.cxf.annotations.Provider;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;

import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import static jakarta.ws.rs.core.HttpHeaders.ACCEPT;
import static org.apache.cxf.message.Message.PROTOCOL_HEADERS;

/*
  Сортировка Accept заголовка, отдающая предпочтение json.
  Таким образом, если сервер получит запрос с "Accept=application/xml,application/json" (клиенту неважно,
  в каком формате он получит свои данные) -- сервер всегда выберет json.
 */
@Provider(value = Provider.Type.InInterceptor)
public class JaxRsAcceptHeaderSorter extends AbstractPhaseInterceptor<Message> {

    public JaxRsAcceptHeaderSorter() {
        super(Phase.RECEIVE);
    }

    @Override
    public void handleMessage(Message message) {
        processAcceptHeader(message);
        processProtocolHeaders(message);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void processProtocolHeaders(Message message) {
        Object protocolHeaders = message.get(PROTOCOL_HEADERS);
        if (!(protocolHeaders instanceof Map headers))
            return;
        Object accept = headers.get(ACCEPT);
        if (!(accept instanceof List list))
            return;
        processListOfAcceptHeaders(list);
    }

    private void processListOfAcceptHeaders(List<Object> headers) {
        if (!headers.isEmpty()) {
            ListIterator<Object> iterator = headers.listIterator();
            while (iterator.hasNext()) {
                if (iterator.next() instanceof String s) {
                    iterator.set(sort(s));
                }
            }
        }
    }

    private void processAcceptHeader(Message message) {
        Object o = message.get(ACCEPT);
        if (o instanceof String s && !s.isBlank()) {
            message.put(ACCEPT, sort(s));
        }
    }

    private String sort(String accept) {
        String[] split = accept.split(",");
        Arrays.sort(split, (s1, s2) -> {
            boolean s1Xml = StringUtils.containsIgnoreCase(s1, "xml");
            boolean s2Xml = StringUtils.containsIgnoreCase(s2, "xml");
            if (s1Xml && !s2Xml)
                return 1;
            else if (!s1Xml && s2Xml)
                return -1;
            else
                return 0;
        });
        return String.join(",", split);
    }

}
