package com.hcltraining;

import com.hcltraining.BookController.BookResponse;
import java.io.IOException;
import java.util.List;
import javax.xml.stream.*;
import org.springframework.http.*;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.stereotype.Component;

// Spring selects this writer for XML. Its usual Jackson converter still handles JSON.
@Component
public class BookXmlConverter extends AbstractHttpMessageConverter<Object> {
    public BookXmlConverter() {
        super(MediaType.APPLICATION_XML);
    }

    @Override
    protected boolean supports(Class<?> type) {
        return type == BookResponse.class || List.class.isAssignableFrom(type);
    }

    // The exercise accepts JSON request bodies and offers XML only as a response.
    @Override
    public boolean canRead(Class<?> type, MediaType mediaType) {
        return false;
    }

    @Override
    protected Object readInternal(Class<?> type, HttpInputMessage input) {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void writeInternal(Object value, HttpOutputMessage output) throws IOException {
        try {
            XMLStreamWriter xml = XMLOutputFactory.newFactory()
                    .createXMLStreamWriter(output.getBody(), "UTF-8");
            if (value instanceof List<?> books) {
                // XML needs one root element, even when the list is empty.
                xml.writeStartElement("books");
                for (Object book : books) {
                    writeBook(xml, (BookResponse) book);
                }
                xml.writeEndElement();
            } else {
                writeBook(xml, (BookResponse) value);
            }
            xml.flush();
        } catch (XMLStreamException error) {
            throw new IOException("Could not write book XML", error);
        }
    }

    private void writeBook(XMLStreamWriter xml, BookResponse book) throws XMLStreamException {
        xml.writeStartElement("book");
        field(xml, "id", Long.toString(book.id()));
        field(xml, "title", book.title());
        field(xml, "author", book.author());
        field(xml, "authorId", Long.toString(book.authorId()));
        if (book.isbn() != null) {
            field(xml, "isbn", book.isbn());
        }
        xml.writeEndElement();
    }

    private void field(XMLStreamWriter xml, String name, String value) throws XMLStreamException {
        xml.writeStartElement(name);
        xml.writeCharacters(value); // Safely escapes characters such as & and <.
        xml.writeEndElement();
    }
}
