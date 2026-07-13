

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import jp.co.sony.csl.dcoes.apis.tools.ccc.impl.mongo_db.MongoDBDealReportingImpl;
import org.objenesis.ObjenesisStd;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class MongoDBDealReportingImplFuzzTest {

    private static final MongoDBDealReportingImpl INSTANCE;
    private static final Method METHOD;

    static {
        try {
            INSTANCE = new ObjenesisStd()
                    .newInstance(MongoDBDealReportingImpl.class);

            METHOD = MongoDBDealReportingImpl.class.getDeclaredMethod(
                    "convertDateTimeField_",
                    JsonObject.class
            );

            METHOD.setAccessible(true);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @FuzzTest(maxDuration = "2m")
    public void fuzzConvertDateTimeField(FuzzedDataProvider data) throws Throwable {

        JsonObject root = buildRandomJson(data);

        try {
            METHOD.invoke(INSTANCE, root);

        } catch (InvocationTargetException e) {

            // Throw the real exception so Jazzer can detect crashes
            throw e.getCause();
        }
    }

    private JsonObject buildRandomJson(FuzzedDataProvider data) {

        JsonObject root = new JsonObject();

        // Interesting keys that trigger branches
        root.put("createdDateTime", data.consumeString(100));
        root.put("updatedDateTime", data.consumeString(100));
        root.put("dateTime", data.consumeString(100));

        // Random key
        root.put(
                data.consumeString(15),
                data.consumeString(100)
        );

        // Nested object
        JsonObject nested = new JsonObject();

        nested.put(
                "nestedDateTime",
                data.consumeString(100)
        );

        nested.put(
                data.consumeString(10),
                data.consumeString(50)
        );

        root.put("nestedObject", nested);

        // Array containing JsonObjects
        JsonArray arr = new JsonArray();

        JsonObject arrObj1 = new JsonObject();
        arrObj1.put("arrayDateTime", data.consumeString(100));

        JsonObject arrObj2 = new JsonObject();
        arrObj2.put(
                data.consumeString(10),
                data.consumeString(40)
        );

        arr.add(arrObj1);
        arr.add(arrObj2);

        root.put("array", arr);

        return root;
    }
}