package com.ashish.notebookmanager.controller;

import com.ashish.notebookmanager.entities.NoteBook;
import com.ashish.notebookmanager.service.NoteBookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
// Removed HATEOAS imports
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.security.InvalidParameterException;
import java.util.List;

@RestController
// ...existing code...
@RequestMapping("/api/notebooks")
public class NoteBookController {

        // Removed EntityLinks injection

    @Autowired
    private NoteBookService noteBookService;


    // GET /api/notebooks (get a list of notebooks)
    @Operation(summary = "Get list of notebooks (Ordered by Id in ascending order), you must specify page number and page size")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful Operation",
                    content = { @Content(mediaType = "application/json") }),
            @ApiResponse(responseCode = "400", description = "Invalid parameters supplied",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal Error",
                    content = @Content)})
    @GetMapping(produces = { "application/json" })
        public ResponseEntity<List<NoteBook>> getnotebooks(@Parameter(description = "Page index (start from 0)") @RequestParam(value = "page") Integer page, @Parameter(description = "Number of records per page") @RequestParam(value = "pageSize") Integer pageSize) {
                List<NoteBook> notebookList = noteBookService.listnotebooks(page,pageSize);
                return new ResponseEntity<>(notebookList, HttpStatus.OK);
    }


    //GET /api/notebooks/1 (get one notebook from the list)
    @Operation(summary = "Get a notebook by its id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the notebook",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = NoteBook.class)) }),
            @ApiResponse(responseCode = "400", description = "Invalid id supplied",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "notebook not found",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal Error",
                    content = @Content) })
    @GetMapping(value = "/{notebookId}", produces = { "application/json" })
        public ResponseEntity<NoteBook> getnotebookById(@Parameter(description = "id of notebook to be retrieved")  @PathVariable int notebookId){
                NoteBook notebook = noteBookService.getnotebookById(notebookId);
                if(notebook!=null) {
                        return new ResponseEntity<>(notebook, HttpStatus.OK);
                }
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
    }


    // POST /api/notebooks (create a notebook)
    @Operation(summary = "Create a new notebook")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "notebook created",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = NoteBook.class)) }),
            @ApiResponse(responseCode = "400", description = "Invalid id supplied",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "notebook not found",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal Error",
                    content = @Content),
            @ApiResponse(responseCode = "409", description = "Duplicate notebook name",
                    content = @Content) })
    @PostMapping
        public ResponseEntity<NoteBook> createnotebook(@RequestBody NoteBook notebook){
                NoteBook storednotebook = noteBookService.createnotebook(notebook);
                if(storednotebook!=null) {
                        return new ResponseEntity<>(storednotebook, HttpStatus.CREATED);
                }
                return new ResponseEntity<>(null, HttpStatus.NOT_MODIFIED);
    }


    //PATCH /api/notebooks/1 (update the price of a single notebook)
    @Operation(summary = "Update a notebook by its id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "notebook updated",
                    content = { @Content(mediaType = "application/json",
                            schema = @Schema(implementation = NoteBook.class)) }),
            @ApiResponse(responseCode = "400", description = "Invalid id supplied",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "notebook not found",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal Error",
                    content = @Content),
            @ApiResponse(responseCode = "409", description = "Duplicate notebook name",
                    content = @Content) })
    @PatchMapping(value = "/{notebookId}", produces = { "application/json" })
        public ResponseEntity<NoteBook> updatenotebook(@Parameter(description = "id of notebook to be updated")  @PathVariable int notebookId, @Parameter(description = "notebook updated information")  @RequestBody NoteBook notebook){
                NoteBook storednotebook = noteBookService.updatenotebook(notebookId,notebook);
                if(storednotebook!=null) {
                        return new ResponseEntity<>(storednotebook, HttpStatus.ACCEPTED);
                }
                return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
    }

    // DELETE/api/notebooks/1 (delete a single notebook)
    @Operation(summary = "Delete a notebook by its id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "notebook deleted",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid id supplied",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "notebook not found",
                    content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal Error",
                    content = @Content) })
    @DeleteMapping(value = "/{notebookId}")
        public ResponseEntity<Void> deletenotebook(@Parameter(description = "id of notebook to be deleted")  @PathVariable int notebookId){
                if(noteBookService.deletenotebook(notebookId))
                        return new ResponseEntity<>(null, HttpStatus.ACCEPTED);
                else
                        return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
    }




    // Handling exceptions related to user input
        @ExceptionHandler({ MissingServletRequestParameterException.class, InvalidParameterException.class, MethodArgumentTypeMismatchException.class })
        public ResponseEntity<String> handleUserInputException() {
                return new ResponseEntity<>("Bad Request", HttpStatus.BAD_REQUEST);
        }

    // Handling runtime exception
        @ExceptionHandler({ RuntimeException.class })
        public ResponseEntity<String> handleRuntimeException() {
                return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }



        @ExceptionHandler({ DataIntegrityViolationException.class })
        public ResponseEntity<String> handleDuplicateException() {
                return new ResponseEntity<>(null, HttpStatus.CONFLICT);
        }
}