package com.example.tickets.cucumber;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Calls the application only over HTTP. Cucumber creates a new instance for each scenario. */
@RequiredArgsConstructor
public class ApiSteps {

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final JsonMapper JSON = JsonMapper.shared();

    private final Environment environment;
    private final JdbcClient jdbc;

    private Map<String, String> submitted;
    private HttpResponse<String> response;
    private JsonNode body;

    @When("a ticket is submitted with title {string}, description {string} and priority {string}")
    public void submitTicket(String title, String description, String priority) throws Exception {
        submit(Map.of("title", title, "description", description, "priority", priority));
    }

    @When("a ticket is submitted with priority {string}")
    public void submitTicketWithPriority(String priority) throws Exception {
        submitTicket("Printer broken", "Paper jam", priority);
    }

    @When("a ticket is submitted without a priority")
    public void submitTicketWithoutPriority() throws Exception {
        submit(Map.of("title", "Printer broken", "description", "Paper jam"));
    }

    @When("a ticket is submitted with a title of {int} and a description of {int} {string} characters")
    public void submitTicketOfLength(int titleLength, int descriptionLength, String character) throws Exception {
        submitTicket(character.repeat(titleLength), character.repeat(descriptionLength), "LOW");
    }

    @When("^a ticket is submitted with a (title|description) that is (missing|empty|blank|too long)$")
    public void submitTicketWithInvalidText(String field, String problem) throws Exception {
        var ticket = new LinkedHashMap<>(Map.of("title", "Printer broken", "description", "Paper jam"));
        switch (problem) {
            case "missing" -> ticket.remove(field);
            case "empty" -> ticket.put(field, "");
            case "blank" -> ticket.put(field, "   ");
            default -> ticket.put(field, "a".repeat(field.equals("title") ? 201 : 2001));
        }
        submit(ticket);
    }

    @When("ticket {long} is requested")
    public void requestTicket(long id) throws Exception {
        get("/api/tickets/" + id);
    }

    @When("the health of the service is requested")
    public void requestHealth() throws Exception {
        get("/api/health");
    }

    @Then("the ticket is created")
    public void ticketIsCreated() {
        expectJson(201);
        assertThat(body.propertyNames()).containsExactlyInAnyOrder(
                "id", "title", "description", "priority", "status", "createdAt");
        assertThat(id()).isPositive();
        assertThat(location()).isEqualTo("/api/tickets/" + id());
    }

    @Then("the ticket contains the submitted values")
    public void ticketContainsSubmittedValues() {
        submitted.forEach((field, value) -> assertThat(text(field)).as(field).isEqualTo(value));
    }

    @Then("the ticket has priority {string}")
    public void ticketHasPriority(String priority) {
        assertThat(text("priority")).isEqualTo(priority);
    }

    @Then("the ticket has status {string}")
    public void ticketHasStatus(String status) {
        assertThat(text("status")).isEqualTo(status);
    }

    @Then("the ticket was created just now")
    public void ticketWasCreatedJustNow() {
        assertThat(Duration.between(createdAt(), OffsetDateTime.now()).abs()).isLessThan(Duration.ofMinutes(5));
    }

    /** Reads the row with plain JDBC, so that an error in the application's own mapping cannot hide itself. */
    @Then("the ticket is stored with the same values")
    public void ticketIsStored() {
        jdbc.sql("SELECT title, description, priority, status, created_at FROM tickets WHERE id = :id")
                .param("id", id())
                .query((rs, rowNum) -> {
                    assertThat(rs.getString("title")).isEqualTo(text("title"));
                    assertThat(rs.getString("description")).isEqualTo(text("description"));
                    assertThat(rs.getString("priority")).isEqualTo(text("priority"));
                    assertThat(rs.getString("status")).isEqualTo(text("status"));
                    assertThat(rs.getObject("created_at", OffsetDateTime.class)).isEqualTo(createdAt());
                    return id();
                })
                .single();
    }

    @Then("its location leads to the same ticket")
    public void locationLeadsToSameTicket() throws Exception {
        var created = body;
        get(location());
        expectJson(200);
        assertThat(body).isEqualTo(created);
    }

    @Then("submitting it again creates a different ticket")
    public void submittingAgainCreatesDifferentTicket() throws Exception {
        long firstId = id();
        submit(submitted);
        ticketIsCreated();
        assertThat(id()).isNotEqualTo(firstId);
    }

    @Then("the request is rejected with status {int}")
    public void requestIsRejected(int status) {
        assertThat(response.statusCode()).isEqualTo(status);
        assertThat(contentType()).isEqualTo("application/problem+json");
        assertThat(body.path("status").asInt()).isEqualTo(status);
        assertThat(text("title")).isNotBlank();
    }

    @Then("the explanation is about the {word}")
    public void explanationIsAbout(String field) {
        assertThat(text("detail")).startsWith(field + " ").doesNotContain(";");
    }

    @Then("the explanation is {string}")
    public void explanationIs(String detail) {
        assertThat(text("detail")).isEqualTo(detail);
    }

    @Then("the service is {string} and its database is {string}")
    public void serviceAndDatabaseAre(String status, String database) {
        expectJson(200);
        assertThat(text("status")).isEqualTo(status);
        assertThat(text("database")).isEqualTo(database);
    }

    private void submit(Map<String, String> ticket) throws IOException, InterruptedException {
        submitted = ticket;
        send(request("/api/tickets")
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(JSON.writeValueAsString(ticket))));
    }

    private void get(String path) throws IOException, InterruptedException {
        send(request(path));
    }

    /** Sends the Accept header of a typical browser client. Errors must still be problem+json. */
    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(
                        URI.create("http://localhost:" + environment.getRequiredProperty("local.server.port") + path))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json");
    }

    private void send(HttpRequest.Builder request) throws IOException, InterruptedException {
        response = HTTP.send(request.build(), BodyHandlers.ofString());
        body = JSON.readTree(response.body());
    }

    private void expectJson(int status) {
        assertThat(response.statusCode()).as(response.body()).isEqualTo(status);
        assertThat(contentType()).isEqualTo("application/json");
    }

    private String contentType() {
        return response.headers().firstValue("Content-Type").orElse(null);
    }

    private String location() {
        return response.headers().firstValue("Location").orElse(null);
    }

    private long id() {
        return body.path("id").asLong();
    }

    private OffsetDateTime createdAt() {
        return OffsetDateTime.parse(text("createdAt"));
    }

    private String text(String field) {
        assertThat(body.path(field).isString()).as(field + " is a string").isTrue();
        return body.path(field).asString();
    }
}
