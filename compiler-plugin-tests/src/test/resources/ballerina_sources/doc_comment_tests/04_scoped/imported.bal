import ballerina/jsonschema as js;

# A type in a file that already imports the library.
@js:Meta {title: "Imported"}
type Imported record {|
    int w;
|};
