import yaml, io, os
from yaml.representer import SafeRepresenter
try:
    import ruamel.yaml
    print("ruamel available")
except Exception as e:
    print("no ruamel", e)
