package com.signoraann.javalearning.lesson23;

import com.google.gson.JsonSyntaxException;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserConverterTest {
    private final UserConverter<User> CONVERTER = new UserConverter<>(User.class);
    private static final String ANN_JSON = """
        [
          {
            "name": "Ann",
            "age": 19,
            "hobbies": ["dancing", "reading", "photography"],
            "address": {
              "country": "Belarus",
              "city": "Brest",
              "street": "Lenina",
              "house": "20"
            }
          }
        ]
        """;

    @Test
    void fromJsonHappyPath() {
        List<User> users = CONVERTER.fromJson(new StringReader(ANN_JSON));
        assertNotNull(users);
        assertEquals("Ann", users.getFirst().name());
        assertEquals(19, users.getFirst().age());
        assertTrue(users.getFirst().hobbies().contains("reading"));
        assertEquals("Lenina", users.getFirst().address().street());
    }

    @Test
    void fromJsonEmptyArrayReturnsEmptyList() {
        StringReader reader = new StringReader("[]");
        List<User> users = CONVERTER.fromJson(reader);
        assertTrue(users.isEmpty());
    }

    @Test
    void fromJsonEmptyInputReturnsNull() {
        StringReader reader = new StringReader("");
        List<User> users = CONVERTER.fromJson(reader);
        assertNull(users);
    }

    @Test
    void fromJsonInvalidFormatThrowsJsonSyntaxException() {
        StringReader reader = new StringReader("\"string\"");
        JsonSyntaxException exception = assertThrows(JsonSyntaxException.class, () -> CONVERTER.fromJson(reader));
        assertInstanceOf(IllegalStateException.class, exception.getCause());
    }

    @Test
    void fromJsonSetsNullPostcodeWhenMissingInJson() {
        List<User> users = CONVERTER.fromJson(new StringReader(ANN_JSON));
        assertNull(users.getFirst().address().postcode());
    }

    @Test
    void fromJsonCaseMismatchReturnsNullField() {
        String json = "[{\"name\": \"Ann\", \"Age\": 19}]";
        List<User> users = CONVERTER.fromJson(new StringReader(json));
        assertNull(users.getFirst().age());
    }

    @Test
    void fromJsonNullAgeSetsNullField() {
        String json = "[{\"name\": \"Ann\", \"age\": null}]";
        List<User> users = CONVERTER.fromJson(new StringReader(json));
        assertNull(users.getFirst().age());
    }

    @Test
    void toJsonRoundTrip() {
        Address address = new Address("Belarus", "Brest", "Lenina", "20", 123456);
        User user = new User("Ann", 19, List.of("reading", "dancing"), address);
        List<User> users = List.of(user);
        String json = CONVERTER.toJson(users);
        List<User> backToObject = CONVERTER.fromJson(new StringReader(json));
        assertEquals(users, backToObject);
    }

    @Test
    void toJsonNullListReturnsNullLiteral() {
        String json = CONVERTER.toJson(null);
        assertEquals("null", json);
    }

    @Test
    void toJsonOmitsIncludesNullFields() {
        User user = new User("Ann", null, null, null);
        List<User> users = List.of(user);
        String json = CONVERTER.toJson(users);
        assertFalse(json.contains("\"age\":null"));
    }
}
