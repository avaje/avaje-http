package org.example.myapp.web;

import io.avaje.http.api.Controller;
import io.avaje.http.api.Get;
import io.avaje.http.api.OpenAPIResponse;
import io.avaje.http.api.Post;
import io.avaje.http.api.Path;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@Controller
@Path("/nullmarked")
public class NullMarkedController {

  @Get("/record")
  public NullMarkedRecordDTO findAllRecords() {

    return new NullMarkedRecordDTO("A", null);
  }

  @Get("/class")
  public NullMarkedClassDTO findAll() {
    return new NullMarkedClassDTO();
  }

  @Get("/nonnull")
  public NonNullDTO findNonNull() {
    return new NonNullDTO();
  }

  @Get("/nullable")
  public @Nullable NonNullDTO findNullable() {
    return null;
  }

  @OpenAPIResponse(responseCode = 204, description = "if no data is found")
  @Get("/nullable204")
  public @Nullable NonNullDTO findNullableWith204() {
    return null;
  }

  @Post("/class")
  public void post(NullMarkedClassDTO dto) {
  }

}
