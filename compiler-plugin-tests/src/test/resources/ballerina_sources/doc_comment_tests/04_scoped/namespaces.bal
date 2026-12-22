xmlns "http://example.com/module" as __jsonschema;

function element() returns xml {
    xmlns "http://example.com/local" as '__jsonschema1;
    return xml `<__jsonschema:a><__jsonschema1:b/></__jsonschema:a>`;
}
