import ballerina/jsonschema as js;

# Not used
@'js:Description {value: "Mine"}
type Quoted record {|
    # A documented field
    int q;
|};
