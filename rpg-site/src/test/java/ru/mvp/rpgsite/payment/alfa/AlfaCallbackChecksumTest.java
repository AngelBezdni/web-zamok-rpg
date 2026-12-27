package ru.mvp.rpgsite.payment.alfa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AlfaCallbackChecksumTest {

    @Test
    void signsSortedCallbackParamsWithHmacSha256() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("checksum", "EAF2FB72CAB99FD5067F4BA493DD84F4D79C1589FDE8ED29622F0F07215AA972");
        params.put("mdOrder", "06cf5599-3f17-7c86-bdbc-bd7d00a8b38b");
        params.put("operation", "approved");
        params.put("orderNumber", "2003");
        params.put("status", "1");
        assertEquals(
                "mdOrder;06cf5599-3f17-7c86-bdbc-bd7d00a8b38b;operation;approved;orderNumber;2003;status;1;",
                AlfaCallbackChecksum.payload(params)
        );
        String checksum = AlfaCallbackChecksum.sign(params, "ooc7slpvc61k7sf7ma7p4hrefr");
        assertEquals("EAF2FB72CAB99FD5067F4BA493DD84F4D79C1589FDE8ED29622F0F07215AA972", checksum);
        assertTrue(AlfaCallbackChecksum.matches(params, "ooc7slpvc61k7sf7ma7p4hrefr", params.get("checksum")));
    }
}
