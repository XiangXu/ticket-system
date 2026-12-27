package com.example.tickets.ticket;

import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.stream.Stream;

import com.example.tickets.json.JsonConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(TicketController.class)
@Import(JsonConfiguration.class) // Slice tests do not scan @Configuration classes
class TicketControllerTest {

    private static final OffsetDateTime CREATED_AT = OffsetDateTime.parse("2026-01-02T03:04:05.678Z");

    @Autowired
    MockMvc mvc;

    @MockitoBean
    TicketService tickets;

    @Test
    void createsTicket() throws Exception {
        echoCreatedTicket();

        create(json("打印机坏了", "三楼打印机卡纸", "\"HIGH\""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tickets/1"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("打印机坏了"))
                .andExpect(jsonPath("$.description").value("三楼打印机卡纸"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-02T03:04:05.678Z"));
    }

    @Test
    void defaultsToMediumPriority() throws Exception {
        echoCreatedTicket();

        create("{\"title\":\"t\",\"description\":\"d\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value("MEDIUM"));

        verify(tickets).create(new CreateTicketRequest("t", "d", Priority.MEDIUM));
    }

    @ParameterizedTest
    @EnumSource(Priority.class)
    void acceptsEveryPriority(Priority priority) throws Exception {
        echoCreatedTicket();

        create(json("t", "d", "\"" + priority + "\""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value(priority.name()));
    }

    /** An emoji takes two UTF-16 units, which confirms that length is counted in code points. */
    @ParameterizedTest
    @ValueSource(strings = {"a", "中", "\uD83D\uDE00"})
    void acceptsTitleAndDescriptionAtMaxLength(String character) throws Exception {
        echoCreatedTicket();

        create(json(character.repeat(200), character.repeat(2000), "\"LOW\"")).andExpect(status().isCreated());
    }

    static Stream<Arguments> invalidTexts() {
        return Stream.of("title", "description").flatMap(field -> Stream.of(
                Arguments.of(field, null),
                Arguments.of(field, "null"),
                Arguments.of(field, "\"\""),
                Arguments.of(field, "\"   \""),
                Arguments.of(field, "\"\\t\\n\""),
                Arguments.of(field, "\"\u3000\""),
                Arguments.of(field, "\"\u00a0\""),
                Arguments.of(field, "\" \u00a0\\t\""),
                Arguments.of(field, "\"" + "a".repeat(field.equals("title") ? 201 : 2001) + "\"")));
    }

    /** value is raw JSON; null means the field is omitted. */
    @ParameterizedTest
    @MethodSource("invalidTexts")
    void rejectsInvalidText(String field, String value) throws Exception {
        String other = field.equals("title") ? "description" : "title";
        String body = "{\"" + other + "\":\"ok\"" + (value == null ? "" : ",\"" + field + "\":" + value) + "}";

        expectProblem(create(body), 400)
                .andExpect(jsonPath("$.detail").value(startsWith(field + " ")));
        verifyNoInteractions(tickets);
    }

    @Test
    void reportsEveryInvalidField() throws Exception {
        expectProblem(create("{}"), 400)
                .andExpect(jsonPath("$.detail").value(
                        "description must not be blank and must be at most 2000 characters; "
                                + "title must not be blank and must be at most 200 characters"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "1.5", "true", "false", "[]", "{}"})
    void rejectsNonStringText(String value) throws Exception {
        expectProblem(create("{\"title\":" + value + ",\"description\":\"d\"}"), 400);
        expectProblem(create("{\"title\":\"t\",\"description\":" + value + "}"), 400);
        verifyNoInteractions(tickets);
    }

    @Test
    void rejectsUnsupportedAcceptBeforeCreating() throws Exception {
        expectProblem(mvc.perform(post("/api/tickets")
                .accept(MediaType.APPLICATION_XML)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("t", "d", "\"LOW\""))), 406);
        verifyNoInteractions(tickets);
    }

    /** Browser clients usually send this Accept header; errors must still be problem+json. */
    @Test
    void errorsAreProblemsWhenClientAcceptsJson() throws Exception {
        when(tickets.get(99)).thenThrow(new TicketNotFoundException(99));

        expectProblem(mvc.perform(post("/api/tickets")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")), 400);
        expectProblem(mvc.perform(get("/api/tickets/99").accept(MediaType.APPLICATION_JSON)), 404);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"URGENT\"", "\"high\"", "\"\"", "\" \"", "0", "true", "{}"})
    void rejectsInvalidPriority(String priority) throws Exception {
        expectProblem(create(json("t", "d", priority)), 400);
        verifyNoInteractions(tickets);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "[]", "null", "not json"})
    void rejectsUnreadableBody(String body) throws Exception {
        expectProblem(create(body), 400);
        verifyNoInteractions(tickets);
    }

    @Test
    void returnsTicket() throws Exception {
        when(tickets.get(7)).thenReturn(
                new Ticket(7, "t", "d", Priority.LOW, TicketStatus.IN_PROGRESS, CREATED_AT));

        mvc.perform(get("/api/tickets/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.title").value("t"))
                .andExpect(jsonPath("$.description").value("d"))
                .andExpect(jsonPath("$.priority").value("LOW"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.createdAt").value("2026-01-02T03:04:05.678Z"));
    }

    @Test
    void returns404WhenTicketDoesNotExist() throws Exception {
        when(tickets.get(99)).thenThrow(new TicketNotFoundException(99));

        expectProblem(mvc.perform(get("/api/tickets/99")), 404)
                .andExpect(jsonPath("$.detail").value("Ticket 99 not found"));
    }

    @Test
    void frameworkErrorsAreProblems() throws Exception {
        expectProblem(mvc.perform(get("/api/tickets/abc")), 400);
        expectProblem(mvc.perform(get("/api/tickets")), 405);
        expectProblem(mvc.perform(get("/api/nope")), 404);
        expectProblem(mvc.perform(post("/api/tickets").contentType(MediaType.TEXT_PLAIN).content("x")), 415);
    }

    @Test
    void databaseErrorIsProblemWithoutInternalDetails() throws Exception {
        when(tickets.create(any()))
                .thenThrow(new DataIntegrityViolationException("ORA-12899"));

        expectProblem(create(json("t", "d", "\"LOW\"")), 500)
                .andExpect(jsonPath("$.detail").value("Internal server error"));
    }

    private void echoCreatedTicket() {
        when(tickets.create(any())).thenAnswer(call -> {
            CreateTicketRequest request = call.getArgument(0);
            return new Ticket(1, request.title(), request.description(), request.priority(),
                    TicketStatus.OPEN, CREATED_AT);
        });
    }

    private ResultActions create(String body) throws Exception {
        return mvc.perform(post("/api/tickets").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String json(String title, String description, String rawPriority) {
        return "{\"title\":\"%s\",\"description\":\"%s\",\"priority\":%s}".formatted(title, description, rawPriority);
    }

    private static ResultActions expectProblem(ResultActions result, int status) throws Exception {
        return result
                .andExpect(status().is(status))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.title").isNotEmpty());
    }
}
